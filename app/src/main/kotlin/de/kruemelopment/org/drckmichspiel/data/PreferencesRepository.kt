package de.kruemelopment.org.drckmichspiel.data

import android.content.Context
import de.kruemelopment.org.drckmichspiel.model.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Backwards-compatible wrapper around the existing SharedPreferences ("dms" and "Start").
 */
class PreferencesRepository(context: Context) {
    private val dmsPrefs = context.getSharedPreferences(PREFS_DMS, Context.MODE_PRIVATE)
    private val startPrefs = context.getSharedPreferences(PREFS_START, Context.MODE_PRIVATE)

    private val _defaultIdOrTitle = MutableStateFlow(dmsPrefs.getString(KEY_DEFAULT, "").orEmpty())
    val defaultIdOrTitle: StateFlow<String> = _defaultIdOrTitle.asStateFlow()

    private val _senderName = MutableStateFlow(dmsPrefs.getString(KEY_SENDER, DEFAULT_SENDER) ?: DEFAULT_SENDER)
    val senderName: StateFlow<String> = _senderName.asStateFlow()

    private val _hasRated = MutableStateFlow(dmsPrefs.getBoolean(KEY_RATED, false))
    val hasRated: StateFlow<Boolean> = _hasRated.asStateFlow()

    private val _agbAccepted = MutableStateFlow(startPrefs.getBoolean(KEY_AGBS, false))
    val agbAccepted: StateFlow<Boolean> = _agbAccepted.asStateFlow()

    private val _themeMode = MutableStateFlow(
        ThemeMode.fromKey(dmsPrefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.key))
    )
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    fun setDefaultId(id: String) {
        dmsPrefs.edit().putString(KEY_DEFAULT, id).apply()
        _defaultIdOrTitle.value = id
    }

    fun setSenderName(name: String) {
        dmsPrefs.edit().putString(KEY_SENDER, name).apply()
        _senderName.value = name
    }

    fun setHasRated(rated: Boolean) {
        dmsPrefs.edit().putBoolean(KEY_RATED, rated).apply()
        _hasRated.value = rated
    }

    fun setAgbAccepted(accepted: Boolean) {
        startPrefs.edit().putBoolean(KEY_AGBS, accepted).apply()
        _agbAccepted.value = accepted
    }

    fun setThemeMode(mode: ThemeMode) {
        dmsPrefs.edit().putString(KEY_THEME_MODE, mode.key).apply()
        _themeMode.value = mode
    }

    fun isLegacyMigrationDone(): Boolean = dmsPrefs.getBoolean(KEY_MIGRATION_DONE, false)

    fun setLegacyMigrationDone() {
        dmsPrefs.edit().putBoolean(KEY_MIGRATION_DONE, true).apply()
    }

    companion object {
        private const val PREFS_DMS = "dms"
        private const val PREFS_START = "Start"
        private const val KEY_DEFAULT = "default"
        private const val KEY_SENDER = "von"
        private const val KEY_RATED = "bewert"
        private const val KEY_AGBS = "agbs"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_MIGRATION_DONE = "v2_json_migration_done"
        const val DEFAULT_SENDER = "Unbekannt"
    }
}
