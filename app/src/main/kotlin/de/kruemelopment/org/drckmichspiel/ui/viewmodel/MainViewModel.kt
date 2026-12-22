package de.kruemelopment.org.drckmichspiel.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import de.kruemelopment.org.drckmichspiel.data.DrueckMichRepository
import de.kruemelopment.org.drckmichspiel.data.ImportResult
import de.kruemelopment.org.drckmichspiel.data.PreferencesRepository
import de.kruemelopment.org.drckmichspiel.model.DrueckMich
import de.kruemelopment.org.drckmichspiel.model.ThemeMode
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MainUiState(
    val items: List<DrueckMich> = emptyList(),
    val defaultItem: DrueckMich? = null,
    val senderName: String = PreferencesRepository.DEFAULT_SENDER,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val agbAccepted: Boolean = true,
    val hasRated: Boolean = false
)

sealed interface UiMessage {
    data class Text(val text: String) : UiMessage
    data class Res(val resId: Int, val arg: String? = null) : UiMessage
}

class MainViewModel(
    private val repository: DrueckMichRepository,
    private val preferences: PreferencesRepository
) : ViewModel() {

    val uiState: StateFlow<MainUiState> = combine(
        repository.items,
        preferences.defaultIdOrTitle,
        preferences.senderName,
        preferences.themeMode,
        combine(preferences.agbAccepted, preferences.hasRated) { agb, rated -> agb to rated }
    ) { items, defaultKey, sender, themeMode, (agb, rated) ->
        val defaultItem = if (defaultKey.isBlank()) {
            null
        } else {
            val cleaned = defaultKey.removeSuffix(".drmch").trim()
            items.firstOrNull { it.id == cleaned }
                ?: items.firstOrNull { it.title.equals(cleaned, ignoreCase = true) }
        }
        MainUiState(
            items = items,
            defaultItem = defaultItem,
            senderName = sender,
            themeMode = themeMode,
            agbAccepted = agb,
            hasRated = rated
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState(
            agbAccepted = preferences.agbAccepted.value,
            hasRated = preferences.hasRated.value,
            senderName = preferences.senderName.value,
            themeMode = preferences.themeMode.value
        )
    )

    private val _messages = MutableSharedFlow<UiMessage>(extraBufferCapacity = 4)
    val messages = _messages.asSharedFlow()

    fun selectDefault(item: DrueckMich) {
        preferences.setDefaultId(item.id)
    }

    fun deleteItem(id: String) {
        viewModelScope.launch {
            repository.delete(id)
        }
    }

    fun updateSenderName(name: String) {
        val limited = name.take(DrueckMich.MAX_SENDER_NAME_LENGTH)
        preferences.setSenderName(limited)
    }

    fun updateThemeMode(mode: ThemeMode) {
        preferences.setThemeMode(mode)
    }

    fun acceptAgb() {
        preferences.setAgbAccepted(true)
    }

    fun markRated() {
        preferences.setHasRated(true)
    }

    fun importFromUri(uri: Uri, onResult: (ImportResult) -> Unit = {}) {
        viewModelScope.launch {
            val result = repository.importFromUri(uri)
            onResult(result)
        }
    }

    fun findByIdOrTitle(key: String): DrueckMich? = repository.findByIdOrTitle(key)

    fun postMessage(message: UiMessage) {
        _messages.tryEmit(message)
    }

    class Factory(
        private val repository: DrueckMichRepository,
        private val preferences: PreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(repository, preferences) as T
        }
    }
}
