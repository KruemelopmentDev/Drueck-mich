package de.kruemelopment.org.drckmichspiel.data

import de.kruemelopment.org.drckmichspiel.model.DrueckMich
import de.kruemelopment.org.drckmichspiel.model.Gender
import de.kruemelopment.org.drckmichspiel.model.SymbolType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DrueckMichCodecTest {

    private fun sampleDrueckMich(isReceived: Boolean = false): DrueckMich = DrueckMich(
        id = "test-id-1",
        title = "Schule",
        actions = listOf("Kino", "Eis essen", "Tanzen", "Spazieren"),
        boyNames = (1..16).map { "Junge$it" },
        girlNames = (1..16).map { "Maedchen$it" },
        isReceived = isReceived
    )

    @Test
    fun `json roundtrip preserves all fields`() {
        val original = sampleDrueckMich()
        val encoded = DrueckMichCodec.encodeJson(original)
        val decoded = DrueckMichCodec.decodeJson(encoded)

        assertEquals(original, decoded)
    }

    @Test
    fun `decodeLegacy handles trailing newline and shared title`() {
        val actions = listOf("A1", "A2", "A3", "A4")
        val boys = (1..16).map { "B$it" }
        val girls = (1..16).map { "G$it" }
        val raw = (actions + boys + girls + listOf("true", "Pause von Max\n")).joinToString(
            DrueckMichCodec.LEGACY_DELIMITER
        )

        val decoded = DrueckMichCodec.decodeLegacy(raw, fallbackTitle = "fallback.drmch")
        assertNotNull(decoded)
        assertEquals("Pause von Max", decoded!!.title)
        assertTrue(decoded.isReceived)
        assertEquals("Max", decoded.senderName)
        assertEquals(actions, decoded.actions)
        assertEquals(boys, decoded.boyNames)
        assertEquals(girls, decoded.girlNames)
    }

    @Test
    fun `decodeLegacy returns null for corrupt input`() {
        assertNull(DrueckMichCodec.decodeLegacy("", "test"))
        assertNull(DrueckMichCodec.decodeLegacy("nur&teiler%drei&teiler%teile", "test"))
    }

    @Test
    fun `encodeLegacyForShare roundtrips cleanly`() {
        val original = sampleDrueckMich(isReceived = false)
        val (fileName, content) = DrueckMichCodec.encodeLegacyForShare(original, "Tom")

        assertEquals("Schule von Tom.drmch", fileName)
        val imported = DrueckMichCodec.decodeAny(content, fallbackTitle = fileName)
        assertNotNull(imported)
        assertEquals("Schule von Tom", imported!!.title)
        assertTrue(imported.isReceived)
        assertEquals("Tom", imported.senderName)
        assertEquals(original.actions, imported.actions)
        assertEquals(original.boyNames, imported.boyNames)
        assertEquals(original.girlNames, imported.girlNames)
    }

    @Test
    fun `generateUniqueTitle increments cleanly without stacking`() {
        val existing = listOf("Schule", "Schule (2)", "Schule (3)")
        assertEquals("Schule (4)", DrueckMichCodec.generateUniqueTitle("Schule", existing))
        assertEquals("Neu", DrueckMichCodec.generateUniqueTitle("Neu", existing))
    }

    @Test
    fun `sanitizeFileName strips dangerous characters and newlines`() {
        assertEquals("A_B_C", DrueckMichCodec.sanitizeFileName("A/B:C\n"))
        assertEquals("drueck_mich", DrueckMichCodec.sanitizeFileName("..."))
    }

    @Test
    fun `resolveName matches exact legacy index formula for all 32 combinations`() {
        val dm = sampleDrueckMich()
        for (symbol in SymbolType.entries) {
            for (number in 1..4) {
                val expectedIndex = symbol.index * 4 + (number - 1) + 1
                assertEquals("Junge$expectedIndex", dm.resolveName(Gender.BOY, symbol, number))
                assertEquals("Maedchen$expectedIndex", dm.resolveName(Gender.GIRL, symbol, number))
            }
        }
        assertFalse(dm.isReceived)
    }
}
