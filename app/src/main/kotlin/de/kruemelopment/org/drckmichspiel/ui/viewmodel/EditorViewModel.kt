package de.kruemelopment.org.drckmichspiel.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import de.kruemelopment.org.drckmichspiel.data.DrueckMichCodec
import de.kruemelopment.org.drckmichspiel.data.DrueckMichRepository
import de.kruemelopment.org.drckmichspiel.model.DrueckMich
import de.kruemelopment.org.drckmichspiel.model.SymbolType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class EditorUiState(
    val editingId: String? = null,
    val step: Int = 0, // 0 = Title & Actions, 1..4 = SymbolType(0..3)
    val title: String = "",
    val actions: List<String> = List(DrueckMich.ACTION_COUNT) { "" },
    val boyNames: List<String> = List(DrueckMich.NAMES_PER_GENDER) { "" },
    val girlNames: List<String> = List(DrueckMich.NAMES_PER_GENDER) { "" },
    val showValidationError: Boolean = false,
    val isSaving: Boolean = false
) {
    val isEditing: Boolean get() = editingId != null
    val totalSteps: Int get() = 5
    val currentSymbol: SymbolType? get() = if (step in 1..4) SymbolType.fromIndex(step - 1) else null
    val isLastStep: Boolean get() = step == totalSteps - 1
}

class EditorViewModel(
    private val repository: DrueckMichRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditorUiState())
    val uiState: StateFlow<EditorUiState> = _uiState.asStateFlow()

    fun startNew() {
        _uiState.value = EditorUiState()
    }

    fun startEdit(item: DrueckMich) {
        _uiState.value = EditorUiState(
            editingId = item.id,
            step = 0,
            title = item.title.take(DrueckMich.MAX_TITLE_LENGTH),
            actions = item.actions,
            boyNames = item.boyNames,
            girlNames = item.girlNames
        )
    }

    fun updateTitle(value: String) {
        val cleaned = value.replace("\n", "").take(DrueckMich.MAX_TITLE_LENGTH)
        _uiState.update { it.copy(title = cleaned, showValidationError = false) }
    }

    fun updateAction(index: Int, value: String) {
        if (index !in 0 until DrueckMich.ACTION_COUNT) return
        val cleaned = value.replace("\n", "")
        _uiState.update { state ->
            val updated = state.actions.toMutableList().apply { this[index] = cleaned }
            state.copy(actions = updated, showValidationError = false)
        }
    }

    fun updateBoyName(symbol: SymbolType, numberIndex: Int, value: String) {
        val idx = symbol.index * 4 + numberIndex
        if (idx !in 0 until DrueckMich.NAMES_PER_GENDER) return
        val cleaned = value.replace("\n", "")
        _uiState.update { state ->
            val updated = state.boyNames.toMutableList().apply { this[idx] = cleaned }
            state.copy(boyNames = updated, showValidationError = false)
        }
    }

    fun updateGirlName(symbol: SymbolType, numberIndex: Int, value: String) {
        val idx = symbol.index * 4 + numberIndex
        if (idx !in 0 until DrueckMich.NAMES_PER_GENDER) return
        val cleaned = value.replace("\n", "")
        _uiState.update { state ->
            val updated = state.girlNames.toMutableList().apply { this[idx] = cleaned }
            state.copy(girlNames = updated, showValidationError = false)
        }
    }

    fun isCurrentStepValid(state: EditorUiState = _uiState.value): Boolean {
        return if (state.step == 0) {
            state.title.isNotBlank() && state.actions.all { it.isNotBlank() }
        } else {
            val base = (state.step - 1) * 4
            val boysOk = (0..3).all { state.boyNames[base + it].isNotBlank() }
            val girlsOk = (0..3).all { state.girlNames[base + it].isNotBlank() }
            boysOk && girlsOk
        }
    }

    fun nextStepOrSave(onSaved: (DrueckMich, Boolean) -> Unit, onError: () -> Unit) {
        val current = _uiState.value
        if (!isCurrentStepValid(current)) {
            _uiState.update { it.copy(showValidationError = true) }
            return
        }

        if (!current.isLastStep) {
            _uiState.update { it.copy(step = it.step + 1, showValidationError = false) }
            return
        }

        if (current.isSaving) return
        _uiState.update { it.copy(isSaving = true) }

        val wasEditing = current.isEditing
        val item = DrueckMich(
            id = current.editingId ?: UUID.randomUUID().toString(),
            title = DrueckMichCodec.sanitizeLegacyField(current.title),
            actions = current.actions.map(DrueckMichCodec::sanitizeLegacyField),
            boyNames = current.boyNames.map(DrueckMichCodec::sanitizeLegacyField),
            girlNames = current.girlNames.map(DrueckMichCodec::sanitizeLegacyField),
            isReceived = false
        )

        viewModelScope.launch {
            runCatching {
                repository.save(item, setAsDefault = true)
            }.onSuccess { saved ->
                _uiState.value = EditorUiState()
                onSaved(saved, wasEditing)
            }.onFailure {
                _uiState.update { it.copy(isSaving = false) }
                onError()
            }
        }
    }

    fun previousStep(): Boolean {
        val current = _uiState.value
        if (current.step <= 0) return false
        _uiState.update { it.copy(step = it.step - 1, showValidationError = false) }
        return true
    }

    class Factory(
        private val repository: DrueckMichRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return EditorViewModel(repository) as T
        }
    }
}
