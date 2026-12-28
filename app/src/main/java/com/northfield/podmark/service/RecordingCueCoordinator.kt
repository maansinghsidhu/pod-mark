package com.northfield.podmark.service

import android.content.Context
import com.northfield.podmark.data.PodMarkRepository
import com.northfield.podmark.data.local.PodMarkDatabase
import com.northfield.podmark.data.preferences.PodMarkPreferences
import com.northfield.podmark.domain.CueCategory
import com.northfield.podmark.domain.CueMarker
import com.northfield.podmark.domain.TimecodeEngine
import com.northfield.podmark.widget.PodMarkWidgetReceiver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.UUID

object RecordingCueCoordinator {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    suspend fun startOrResumeSession(context: Context) {
        val prefs = PodMarkPreferences(context)
        val snap = prefs.getSnapshot()
        if (!snap.recordingActive) {
            prefs.setRecordingClockState(
                active = true,
                startEpochMs = System.currentTimeMillis(),
                accumulatedMs = snap.accumulatedRecordingMs,
            )
            RecordingCueService.start(context)
            PodMarkWidgetReceiver.requestUpdate(context)
        }
    }

    suspend fun pauseSession(context: Context) {
        val prefs = PodMarkPreferences(context)
        val snap = prefs.getSnapshot()
        if (snap.recordingActive) {
            val elapsed = TimecodeEngine.computeElapsedMs(
                accumulatedMs = snap.accumulatedRecordingMs,
                activeStartEpochMs = snap.recordingStartEpochMs,
                nowEpochMs = System.currentTimeMillis(),
            )
            prefs.setRecordingClockState(
                active = false,
                startEpochMs = null,
                accumulatedMs = elapsed,
            )
            RecordingCueService.update(context)
            PodMarkWidgetReceiver.requestUpdate(context)
        }
    }

    suspend fun stopAndResetSession(context: Context) {
        val prefs = PodMarkPreferences(context)
        val snap = prefs.getSnapshot()
        val elapsed = TimecodeEngine.computeElapsedMs(
            accumulatedMs = snap.accumulatedRecordingMs,
            activeStartEpochMs = snap.recordingStartEpochMs,
            nowEpochMs = System.currentTimeMillis(),
        )
        val repo = PodMarkRepository(PodMarkDatabase.getInstance(context).podMarkDao())
        repo.updateEpisodeDuration(snap.activeEpisodeId, elapsed)
        prefs.setRecordingClockState(
            active = false,
            startEpochMs = null,
            accumulatedMs = 0L,
        )
        RecordingCueService.stop(context)
        PodMarkWidgetReceiver.requestUpdate(context)
    }

    suspend fun stampCueFromExternalTrigger(
        context: Context,
        category: CueCategory,
        defaultLabel: String,
    ): CueMarker {
        val prefs = PodMarkPreferences(context)
        val repo = PodMarkRepository(PodMarkDatabase.getInstance(context).podMarkDao())
        repo.ensureSeeded()
        var snap = prefs.getSnapshot()
        val now = System.currentTimeMillis()
        if (!snap.recordingActive && snap.accumulatedRecordingMs == 0L) {
            prefs.setRecordingClockState(
                active = true,
                startEpochMs = now,
                accumulatedMs = 0L,
            )
            snap = prefs.getSnapshot()
            RecordingCueService.start(context)
        }
        val elapsed = TimecodeEngine.computeElapsedMs(
            accumulatedMs = snap.accumulatedRecordingMs,
            activeStartEpochMs = snap.recordingStartEpochMs,
            nowEpochMs = now,
        )
        val marker = CueMarker(
            id = "cue_${UUID.randomUUID().toString().take(8)}",
            episodeId = snap.activeEpisodeId,
            elapsedMs = elapsed,
            category = category,
            label = defaultLabel,
            createdAtEpochMs = now,
        )
        repo.upsertCueMarker(marker)
        repo.updateEpisodeDuration(snap.activeEpisodeId, elapsed)
        PodMarkWidgetReceiver.requestUpdate(context)
        return marker
    }

    fun launchBackgroundStamp(
        context: Context,
        category: CueCategory,
        defaultLabel: String,
    ) {
        scope.launch {
            stampCueFromExternalTrigger(context.applicationContext, category, defaultLabel)
        }
    }
}
