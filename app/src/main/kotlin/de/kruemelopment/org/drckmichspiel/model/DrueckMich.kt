package de.kruemelopment.org.drckmichspiel.model

import kotlinx.serialization.Serializable
import java.util.UUID

enum class Gender {
    BOY,
    GIRL
}

enum class SymbolType(val index: Int) {
    CIRCLE(0),
    RECTANGLE(1),
    SQUARE(2),
    SMILEY(3);

    companion object {
        fun fromIndex(index: Int): SymbolType =
            entries.firstOrNull { it.index == index } ?: CIRCLE
    }
}

enum class ThemeMode(val key: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromKey(key: String?): ThemeMode =
            entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}

@Serializable
data class DrueckMich(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val actions: List<String>,
    val boyNames: List<String>,
    val girlNames: List<String>,
    val isReceived: Boolean = false,
    val senderName: String? = null
) {
    init {
        require(actions.size == ACTION_COUNT) { "Expected $ACTION_COUNT actions, got ${actions.size}" }
        require(boyNames.size == NAMES_PER_GENDER) { "Expected $NAMES_PER_GENDER boy names, got ${boyNames.size}" }
        require(girlNames.size == NAMES_PER_GENDER) { "Expected $NAMES_PER_GENDER girl names, got ${girlNames.size}" }
    }

    /**
     * Resolves the name for a given [gender], [symbol] (0..3) and [number] (1..4).
     * Matches the exact legacy index mapping: symbol.index * 4 + (number - 1).
     */
    fun resolveName(gender: Gender, symbol: SymbolType, number: Int): String {
        require(number in 1..4) { "Number must be in 1..4, got $number" }
        val idx = symbol.index * 4 + (number - 1)
        return when (gender) {
            Gender.BOY -> boyNames[idx]
            Gender.GIRL -> girlNames[idx]
        }
    }

    companion object {
        const val ACTION_COUNT = 4
        const val NAMES_PER_GENDER = 16
        const val MAX_TITLE_LENGTH = 20
        const val MAX_SENDER_NAME_LENGTH = 20
    }
}
