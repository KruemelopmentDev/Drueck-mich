package de.kruemelopment.org.drckmichspiel.ui.viewmodel

import de.kruemelopment.org.drckmichspiel.model.DrueckMich
import de.kruemelopment.org.drckmichspiel.model.Gender
import de.kruemelopment.org.drckmichspiel.model.SymbolType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameViewModelTest {

    private val sample = DrueckMich(
        id = "1",
        title = "Test",
        actions = listOf("Kino", "Eis", "Park", "Spiel"),
        boyNames = (1..16).map { "Boy$it" },
        girlNames = (1..16).map { "Girl$it" }
    )

    @Test
    fun `full game flow resolves correct name`() {
        val vm = GameViewModel()
        vm.startGame(sample)
        assertEquals(GameStep.GENDER, vm.uiState.value.step)

        vm.selectGender(Gender.GIRL)
        assertEquals(GameStep.ACTION, vm.uiState.value.step)

        vm.selectAction("Park")
        assertEquals(GameStep.NUMBER_AND_SYMBOL, vm.uiState.value.step)

        vm.toggleNumber(3)
        assertEquals(3, vm.uiState.value.selectedNumber)
        assertEquals(GameStep.NUMBER_AND_SYMBOL, vm.uiState.value.step)

        // Toggling same number deselects it
        vm.toggleNumber(3)
        assertNull(vm.uiState.value.selectedNumber)

        vm.toggleNumber(2)
        vm.toggleSymbol(SymbolType.SQUARE) // index 2 -> 2*4 + (2-1) = 9 -> "Girl10"

        assertEquals(GameStep.RESULT, vm.uiState.value.step)
        assertEquals("Girl10", vm.uiState.value.resolvedName)
        assertEquals("Park", vm.uiState.value.selectedAction)
    }

    @Test
    fun `stepBack navigates backwards through steps`() {
        val vm = GameViewModel()
        vm.startGame(sample)
        vm.selectGender(Gender.BOY)
        vm.selectAction("Kino")

        assertTrue(vm.stepBack())
        assertEquals(GameStep.ACTION, vm.uiState.value.step)

        assertTrue(vm.stepBack())
        assertEquals(GameStep.GENDER, vm.uiState.value.step)

        assertFalse(vm.stepBack())
    }
}
