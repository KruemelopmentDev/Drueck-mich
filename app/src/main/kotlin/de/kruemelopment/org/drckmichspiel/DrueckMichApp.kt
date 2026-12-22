package de.kruemelopment.org.drckmichspiel

import android.app.Application
import de.kruemelopment.org.drckmichspiel.data.DrueckMichRepository
import de.kruemelopment.org.drckmichspiel.data.PreferencesRepository
import de.kruemelopment.org.drckmichspiel.widget.WidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class DrueckMichApp : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var preferencesRepository: PreferencesRepository
        private set

    lateinit var drueckMichRepository: DrueckMichRepository
        private set

    override fun onCreate() {
        super.onCreate()
        preferencesRepository = PreferencesRepository(this)
        drueckMichRepository = DrueckMichRepository(
            context = this,
            preferences = preferencesRepository,
            onDataChanged = { WidgetUpdater.updateAllWidgets(this) }
        )
        appScope.launch {
            drueckMichRepository.initialize()
            WidgetUpdater.updateAllWidgets(this@DrueckMichApp)
        }
    }
}
