package de.kruemelopment.org.drckmichspiel.widget

import android.content.Context
import androidx.glance.appwidget.updateAll
import de.kruemelopment.org.drckmichspiel.ButtonGlanceWidget
import de.kruemelopment.org.drckmichspiel.ListeGlanceWidget

object WidgetUpdater {
    suspend fun updateAllWidgets(context: Context) {
        runCatching { ButtonGlanceWidget().updateAll(context) }
        runCatching { ListeGlanceWidget().updateAll(context) }
    }
}
