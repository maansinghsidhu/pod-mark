package com.northfield.podmark.widget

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
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.northfield.podmark.MainActivity
import com.northfield.podmark.R
import com.northfield.podmark.data.local.PodMarkDatabase
import com.northfield.podmark.data.preferences.PodMarkPreferences
import com.northfield.podmark.domain.TimecodeEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class PodMarkGlanceWidget : GlanceAppWidget() {

    override suspend fun provideGlance(
        context: Context,
        id: GlanceId,
    ) {
        val db = PodMarkDatabase.getInstance(context).podMarkDao()
        val prefs = PodMarkPreferences(context).getSnapshot()
        val episodes = db.getAllEpisodes()
        val activeEp = episodes.firstOrNull { it.id == prefs.activeEpisodeId } ?: episodes.firstOrNull()
        val cues = if (activeEp != null) {
            db.getAllCueMarkers().filter { it.episodeId == activeEp.id }
        } else {
            emptyList()
        }
        val lastCueStamp = cues.maxByOrNull { it.elapsedMs }?.let {
            TimecodeEngine.formatYouTubeTimestamp(it.elapsedMs)
        } ?: "00:00"

        provideContent {
            GlanceTheme {
                WidgetContent(
                    context = context,
                    episodeTitle = activeEp?.title ?: context.getString(R.string.app_name),
                    cueCount = cues.size,
                    lastCueStamp = lastCueStamp,
                    isRecording = prefs.recordingActive,
                )
            }
        }
    }

    @Composable
    private fun WidgetContent(
        context: Context,
        episodeTitle: String,
        cueCount: Int,
        lastCueStamp: String,
        isRecording: Boolean,
    ) {
        val openCueIntent = Intent(context, MainActivity::class.java).apply {
            action = ACTION_OPEN_CUE_DECK
        }
        val openSponsorIntent = Intent(context, MainActivity::class.java).apply {
            action = ACTION_OPEN_SPONSOR
        }

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(GlanceTheme.colors.surface)
                .padding(14.dp)
                .clickable(actionStartActivity(openCueIntent)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = context.getString(R.string.app_name),
                    style = TextStyle(
                        color = GlanceTheme.colors.primary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
                Spacer(modifier = GlanceModifier.defaultWeight())
                Text(
                    text = if (isRecording) {
                        context.getString(R.string.status_rec)
                    } else {
                        context.getString(R.string.status_standby)
                    },
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurfaceVariant,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                )
            }
            Spacer(modifier = GlanceModifier.height(4.dp))
            Text(
                text = episodeTitle,
                maxLines = 1,
                style = TextStyle(
                    color = GlanceTheme.colors.onSurface,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Spacer(modifier = GlanceModifier.height(6.dp))
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = context.getString(R.string.widget_cues_last, cueCount, lastCueStamp),
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurfaceVariant,
                        fontSize = 12.sp,
                    ),
                )
                Spacer(modifier = GlanceModifier.defaultWeight())
                Text(
                    text = context.getString(R.string.nav_sponsor),
                    modifier = GlanceModifier
                        .background(GlanceTheme.colors.secondaryContainer)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .clickable(actionStartActivity(openSponsorIntent)),
                    style = TextStyle(
                        color = GlanceTheme.colors.onSecondaryContainer,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
        }
    }

    companion object {
        const val ACTION_OPEN_CUE_DECK = "com.northfield.podmark.action.OPEN_CUE_DECK"
        const val ACTION_OPEN_SPONSOR = "com.northfield.podmark.action.OPEN_SPONSOR"
    }
}

class PodMarkWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = PodMarkGlanceWidget()

    companion object {
        private val widgetScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        fun requestUpdate(context: Context) {
            widgetScope.launch {
                runCatching {
                    val manager = GlanceAppWidgetManager(context.applicationContext)
                    val ids = manager.getGlanceIds(PodMarkGlanceWidget::class.java)
                    ids.forEach { glanceId ->
                        PodMarkGlanceWidget().update(context.applicationContext, glanceId)
                    }
                }
            }
        }
    }
}
