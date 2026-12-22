package de.kruemelopment.org.drckmichspiel.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import de.kruemelopment.org.drckmichspiel.model.DrueckMich
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File

sealed interface ImportResult {
    data class Success(val drueckMich: DrueckMich) : ImportResult
    data object NotADrueckMich : ImportResult
    data object Failed : ImportResult
}

class DrueckMichRepository(
    private val context: Context,
    private val preferences: PreferencesRepository,
    private val onDataChanged: suspend () -> Unit = {}
) {
    private val storageDir: File
        get() = File(context.filesDir, STORAGE_DIR_NAME).apply { mkdirs() }

    private val _items = MutableStateFlow<List<DrueckMich>>(emptyList())
    val items: StateFlow<List<DrueckMich>> = _items.asStateFlow()

    suspend fun initialize() = withContext(Dispatchers.IO) {
        migrateLegacyFilesIfNeeded()
        reloadInternal()
    }

    /**
     * Synchronous snapshot helper for Glance widgets.
     */
    fun loadSnapshotSync(): List<DrueckMich> {
        val files = storageDir.listFiles { file -> file.isFile && file.extension == "json" }
            ?: return emptyList()
        return files.mapNotNull { file ->
            runCatching { DrueckMichCodec.decodeJson(file.readText(Charsets.UTF_8)) }.getOrNull()
        }.sortedBy { it.title.lowercase() }
    }

    private fun reloadInternal() {
        _items.value = loadSnapshotSync()
    }

    private fun migrateLegacyFilesIfNeeded() {
        if (preferences.isLegacyMigrationDone()) return

        val externalDir = context.getExternalFilesDir(null)
        if (externalDir != null && externalDir.exists()) {
            val legacyFiles = externalDir.listFiles { file ->
                file.isFile && file.name.endsWith(".drmch", ignoreCase = true)
            }.orEmpty()

            val currentDefaultTitle = preferences.defaultIdOrTitle.value
            var migratedDefaultId: String? = null
            val existingTitles = loadSnapshotSync().map { it.title }.toMutableList()

            for (legacyFile in legacyFiles) {
                val raw = runCatching { legacyFile.readText(Charsets.UTF_8) }.getOrNull() ?: continue
                val baseName = legacyFile.nameWithoutExtension
                val parsed = DrueckMichCodec.decodeLegacy(raw, fallbackTitle = baseName) ?: continue

                val uniqueTitle = DrueckMichCodec.generateUniqueTitle(parsed.title, existingTitles)
                val finalItem = parsed.copy(title = uniqueTitle)

                val targetFile = File(storageDir, "${finalItem.id}.json")
                val written = runCatching {
                    targetFile.writeText(DrueckMichCodec.encodeJson(finalItem), Charsets.UTF_8)
                    true
                }.getOrDefault(false)

                if (written) {
                    existingTitles.add(finalItem.title)
                    if (currentDefaultTitle.isNotEmpty() &&
                        (baseName.equals(currentDefaultTitle, ignoreCase = true) ||
                            parsed.title.equals(currentDefaultTitle, ignoreCase = true))
                    ) {
                        migratedDefaultId = finalItem.id
                    }
                    // Archive legacy file so it isn't re-imported while preserving backup
                    val archiveDir = File(externalDir, "migrated_backup").apply { mkdirs() }
                    legacyFile.renameTo(File(archiveDir, legacyFile.name))
                }
            }

            if (migratedDefaultId != null) {
                preferences.setDefaultId(migratedDefaultId)
            }
        }
        preferences.setLegacyMigrationDone()
    }

    fun getById(id: String): DrueckMich? = _items.value.firstOrNull { it.id == id }

    /**
     * Resolves an item by ID or legacy title (e.g. from older widgets or SharedPreferences).
     */
    fun findByIdOrTitle(key: String): DrueckMich? {
        if (key.isBlank()) return null
        val cleaned = key.removeSuffix(".drmch").trim()
        return _items.value.firstOrNull { it.id == cleaned }
            ?: _items.value.firstOrNull { it.title.equals(cleaned, ignoreCase = true) }
    }

    fun getDefaultDrueckMich(): DrueckMich? {
        val key = preferences.defaultIdOrTitle.value
        return findByIdOrTitle(key)
    }

    suspend fun save(item: DrueckMich, setAsDefault: Boolean = true): DrueckMich =
        withContext(Dispatchers.IO) {
            val otherTitles = _items.value
                .filter { it.id != item.id }
                .map { it.title }
            val uniqueTitle = DrueckMichCodec.generateUniqueTitle(item.title, otherTitles)
            val finalItem = item.copy(title = uniqueTitle)

            val tempFile = File(storageDir, "${finalItem.id}.json.tmp")
            val targetFile = File(storageDir, "${finalItem.id}.json")
            tempFile.writeText(DrueckMichCodec.encodeJson(finalItem), Charsets.UTF_8)
            if (!tempFile.renameTo(targetFile)) {
                targetFile.writeText(DrueckMichCodec.encodeJson(finalItem), Charsets.UTF_8)
                tempFile.delete()
            }

            if (setAsDefault) {
                preferences.setDefaultId(finalItem.id)
            }
            reloadInternal()
            onDataChanged()
            finalItem
        }

    suspend fun delete(id: String) = withContext(Dispatchers.IO) {
        val file = File(storageDir, "$id.json")
        if (file.exists()) {
            file.delete()
        }
        val currentDefault = preferences.defaultIdOrTitle.value
        val deletedItem = _items.value.firstOrNull { it.id == id }
        if (currentDefault == id || (deletedItem != null && currentDefault.equals(deletedItem.title, ignoreCase = true))) {
            preferences.setDefaultId("")
        }
        reloadInternal()
        onDataChanged()
    }

    suspend fun importFromUri(uri: Uri): ImportResult = withContext(Dispatchers.IO) {
        val displayName = resolveDisplayName(uri)
        if (!displayName.contains("drmch", ignoreCase = true) &&
            !displayName.endsWith(".json", ignoreCase = true)
        ) {
            // Still try to inspect content in case a messenger stripped the extension
            val peek = readUriText(uri) ?: return@withContext ImportResult.NotADrueckMich
            if (!peek.contains(DrueckMichCodec.LEGACY_DELIMITER) && !peek.trimStart().startsWith("{")) {
                return@withContext ImportResult.NotADrueckMich
            }
            val parsed = DrueckMichCodec.decodeAny(peek, fallbackTitle = displayName)
                ?: return@withContext ImportResult.NotADrueckMich
            val saved = save(parsed.copy(isReceived = true), setAsDefault = false)
            return@withContext ImportResult.Success(saved)
        }

        val raw = readUriText(uri) ?: return@withContext ImportResult.Failed
        val parsed = DrueckMichCodec.decodeAny(raw, fallbackTitle = displayName)
            ?: return@withContext ImportResult.NotADrueckMich

        val saved = save(parsed.copy(isReceived = true), setAsDefault = false)
        ImportResult.Success(saved)
    }

    private fun readUriText(uri: Uri): String? = runCatching {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            stream.bufferedReader(Charsets.UTF_8).readText()
        }
    }.getOrNull()

    private fun resolveDisplayName(uri: Uri): String {
        if (uri.scheme == "content") {
            runCatching {
                context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                    ?.use { cursor ->
                        if (cursor.moveToFirst()) {
                            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                            if (idx >= 0) {
                                cursor.getString(idx)?.let { return it }
                            }
                        }
                    }
            }
        }
        return uri.path?.substringAfterLast('/').orEmpty()
    }

    companion object {
        private const val STORAGE_DIR_NAME = "drueckmich_v2"
    }
}
