package de.kruemelopment.org.drckmichspiel

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import de.kruemelopment.org.drckmichspiel.model.DrueckMich

class WigetListe : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = ListeGlanceWidget()
}

class ListeGlanceWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as? DrueckMichApp
        val items = if (app != null) {
            app.drueckMichRepository.initialize()
            app.drueckMichRepository.loadSnapshotSync()
        } else {
            emptyList()
        }

        provideContent {
            GlanceTheme {
                ListeWidgetContent(context = context, items = items)
            }
        }
    }
}

@Composable
private fun ListeWidgetContent(
    context: Context,
    items: List<DrueckMich>
) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(22.dp)
            .background(GlanceTheme.colors.widgetBackground)
            .padding(12.dp)
    ) {
        Text(
            text = context.getString(R.string.app_name),
            style = TextStyle(
                color = GlanceTheme.colors.primary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            ),
            modifier = GlanceModifier.padding(bottom = 8.dp, start = 4.dp)
        )

        if (items.isEmpty()) {
            val openAppIntent = Intent(context, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .cornerRadius(14.dp)
                    .background(GlanceTheme.colors.surfaceVariant)
                    .clickable(actionStartActivity(openAppIntent))
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = context.getString(R.string.no_dms),
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurfaceVariant,
                        fontSize = 14.sp
                    )
                )
            }
        } else {
            LazyColumn(modifier = GlanceModifier.fillMaxSize()) {
                items(items, itemId = { it.id.hashCode().toLong() }) { item ->
                    val playIntent = Intent(context, MainActivity::class.java).apply {
                        putExtra(MainActivity.EXTRA_DRUECK_MICH, item.id)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    }
                    Column(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                    ) {
                        Box(
                            modifier = GlanceModifier
                                .fillMaxWidth()
                                .cornerRadius(14.dp)
                                .background(GlanceTheme.colors.secondaryContainer)
                                .clickable(actionStartActivity(playIntent))
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = item.title,
                                style = TextStyle(
                                    color = GlanceTheme.colors.onSecondaryContainer,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                maxLines = 1
                            )
                        }
                        Spacer(modifier = GlanceModifier.height(2.dp))
                    }
                }
            }
        }
    }
}
