package de.kruemelopment.org.drckmichspiel.data

import de.kruemelopment.org.drckmichspiel.model.DrueckMich
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

object DrueckMichCodec {
    const val LEGACY_DELIMITER = "&teiler%"

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
    }

    fun encodeJson(dm: DrueckMich): String = json.encodeToString(dm)

    fun decodeJson(raw: String): DrueckMich? = runCatching {
        json.decodeFromString<DrueckMich>(raw)
    }.getOrNull()

    /**
     * Decodes a legacy `.drmch` file separated by `&teiler%`.
     * Layout:
     * - 0..3: 4 actions
     * - 4..19: 16 boy names (Circle 1-4, Rectangle 1-4, Square 1-4, Smiley 1-4)
     * - 20..35: 16 girl names (Circle 1-4, Rectangle 1-4, Square 1-4, Smiley 1-4)
     * - 36: "true" / "false" (isReceived)
     * - 37 (optional): shared title ("Title von Sender")
     */
    fun decodeLegacy(rawContent: String, fallbackTitle: String): DrueckMich? {
        val cleaned = rawContent.trim()
        if (cleaned.isEmpty()) return null

        val parts = cleaned.split(LEGACY_DELIMITER)
        if (parts.size < 37) return null

        val actions = parts.subList(0, 4).map { it.trim() }
        val boyNames = parts.subList(4, 20).map { it.trim() }
        val girlNames = parts.subList(20, 36).map { it.trim() }
        val isReceived = parts[36].trim().equals("true", ignoreCase = true)

        val rawTitle = parts.getOrNull(37)?.trim()?.takeIf { it.isNotEmpty() }
            ?: fallbackTitle.removeSuffix(".drmch").trim()

        val finalTitle = rawTitle.ifEmpty { "Unbenannt" }
        val senderName = if (isReceived && finalTitle.contains(" von ")) {
            finalTitle.substringAfterLast(" von ").trim().takeIf { it.isNotEmpty() }
        } else {
            null
        }

        return runCatching {
            DrueckMich(
                id = UUID.randomUUID().toString(),
                title = finalTitle,
                actions = actions,
                boyNames = boyNames,
                girlNames = girlNames,
                isReceived = isReceived,
                senderName = senderName
            )
        }.getOrNull()
    }

    /**
     * Decodes either JSON or legacy `.drmch` format.
     */
    fun decodeAny(rawContent: String, fallbackTitle: String): DrueckMich? {
        val trimmed = rawContent.trim()
        if (trimmed.isEmpty()) return null
        return if (trimmed.startsWith("{")) {
            decodeJson(trimmed)?.copy(id = UUID.randomUUID().toString(), isReceived = true)
        } else {
            decodeLegacy(trimmed, fallbackTitle)
        }
    }

    /**
     * Encodes a [DrueckMich] into the backwards-compatible legacy `.drmch` format for sharing.
     * Returns Pair(safeFileNameWithExtension, content).
     */
    fun encodeLegacyForShare(dm: DrueckMich, senderName: String): Pair<String, String> {
        val cleanSender = sanitizeLegacyField(senderName.trim()).ifEmpty { "Unbekannt" }
        val shareTitle = if (!dm.isReceived) {
            "${sanitizeLegacyField(dm.title)} von $cleanSender"
        } else {
            sanitizeLegacyField(dm.title)
        }

        val segments = buildList {
            addAll(dm.actions.map(::sanitizeLegacyField))
            addAll(dm.boyNames.map(::sanitizeLegacyField))
            addAll(dm.girlNames.map(::sanitizeLegacyField))
            add("true")
            add(shareTitle)
        }

        val content = segments.joinToString(LEGACY_DELIMITER)
        val fileName = "${sanitizeFileName(shareTitle)}.drmch"
        return fileName to content
    }

    fun sanitizeLegacyField(value: String): String =
        value.replace(LEGACY_DELIMITER, " ").replace("\r", " ").replace("\n", " ").trim()

    fun sanitizeFileName(name: String): String {
        val sanitized = name
            .replace(Regex("[\\r\\n]+"), " ")
            .trim()
            .replace(Regex("[\\\\/:*?\"<>|]"), "_")
            .trim('.')
            .trim()
        return sanitized.ifEmpty { "drueck_mich" }
    }

    /**
     * Generates a unique title without stacking "(2)(3)".
     * E.g. "Schule", "Schule (2)", "Schule (3)".
     */
    fun generateUniqueTitle(baseTitle: String, existingTitles: Collection<String>): String {
        val cleanBase = baseTitle.trim().ifEmpty { "Drück mich" }
        val lowerExisting = existingTitles.map { it.lowercase() }.toSet()
        if (cleanBase.lowercase() !in lowerExisting) return cleanBase

        var counter = 2
        while (true) {
            val candidate = "$cleanBase ($counter)"
            if (candidate.lowercase() !in lowerExisting) return candidate
            counter++
        }
    }
}
