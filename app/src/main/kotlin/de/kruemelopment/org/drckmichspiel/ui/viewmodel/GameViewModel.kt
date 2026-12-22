package de.kruemelopment.org.drckmichspiel.ui.viewmodel

import androidx.lifecycle.ViewModel
import de.kruemelopment.org.drckmichspiel.model.DrueckMich
import de.kruemelopment.org.drckmichspiel.model.Gender
import de.kruemelopment.org.drckmichspiel.model.SymbolType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class GameStep {
    GENDER,
    ACTION,
    NUMBER_AND_SYMBOL,
    RESULT
}

data class GameUiState(
    val drueckMich: DrueckMich? = null,
    val step: GameStep = GameStep.GENDER,
    val selectedGender: Gender? = null,
    val selectedAction: String? = null,
    val selectedNumber: Int? = null,
    val selectedSymbol: SymbolType? = null,
    val resolvedName: String? = null
)

class GameViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    fun startGame(drueckMich: DrueckMich) {
        _uiState.value = GameUiState(
            drueckMich = drueckMich,
            step = GameStep.GENDER
        )
    }

    fun selectGender(gender: Gender) {
        _uiState.update { state ->
            state.copy(
                selectedGender = gender,
                step = GameStep.ACTION
            )
        }
    }

    fun selectAction(action: String) {
        _uiState.update { state ->
            state.copy(
                selectedAction = action,
                selectedNumber = null,
                selectedSymbol = null,
                resolvedName = null,
                step = GameStep.NUMBER_AND_SYMBOL
            )
        }
    }

    fun toggleNumber(number: Int) {
        require(number in 1..4)
        _uiState.update { state ->
            val newNumber = if (state.selectedNumber == number) null else number
            resolveIfComplete(state.copy(selectedNumber = newNumber))
        }
    }

    fun toggleSymbol(symbol: SymbolType) {
        _uiState.update { state ->
            val newSymbol = if (state.selectedSymbol == symbol) null else symbol
            resolveIfComplete(state.copy(selectedSymbol = newSymbol))
        }
    }

    private fun resolveIfComplete(state: GameUiState): GameUiState {
        val dm = state.drueckMich ?: return state
        val gender = state.selectedGender ?: return state
        val number = state.selectedNumber ?: return state
        val symbol = state.selectedSymbol ?: return state
        val name = dm.resolveName(gender, symbol, number)
        return state.copy(
            resolvedName = name,
            step = GameStep.RESULT
        )
    }

    /**
     * Navigates one step back inside the game flow.
     * Returns true if handled internally, false if caller should exit the game screen.
     */
    fun stepBack(): Boolean {
        val current = _uiState.value
        return when (current.step) {
            GameStep.GENDER -> false
            GameStep.ACTION -> {
                _uiState.update { it.copy(step = GameStep.GENDER, selectedGender = null) }
                true
            }
            GameStep.NUMBER_AND_SYMBOL -> {
                _uiState.update {
                    it.copy(
                        step = GameStep.ACTION,
                        selectedAction = null,
                        selectedNumber = null,
                        selectedSymbol = null
                    )
                }
                true
            }
            GameStep.RESULT -> false
        }
    }

    fun reset() {
        _uiState.value = GameUiState()
    }
}
