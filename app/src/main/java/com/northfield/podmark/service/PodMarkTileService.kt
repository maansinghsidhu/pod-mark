package com.northfield.podmark.service

import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.northfield.podmark.R
import com.northfield.podmark.data.preferences.PodMarkPreferences
import com.northfield.podmark.domain.CueCategory
import com.northfield.podmark.domain.TimecodeEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class PodMarkTileService : TileService() {

    private val tileScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onStartListening() {
        super.onStartListening()
        tileScope.launch {
            val snap = PodMarkPreferences(applicationContext).getSnapshot()
            val elapsed = TimecodeEngine.computeElapsedMs(
                accumulatedMs = snap.accumulatedRecordingMs,
                activeStartEpochMs = snap.recordingStartEpochMs,
                nowEpochMs = System.currentTimeMillis(),
            )
            updateTileUi(
                active = snap.recordingActive,
                subtitle = if (snap.recordingActive || elapsed > 0L) {
                    TimecodeEngine.formatYouTubeTimestamp(elapsed)
                } else {
                    getString(R.string.tile_tap_to_cue)
                },
            )
        }
    }

    override fun onClick() {
        super.onClick()
        tileScope.launch {
            val marker = RecordingCueCoordinator.stampCueFromExternalTrigger(
                context = applicationContext,
                category = CueCategory.CHAPTER,
                defaultLabel = getString(R.string.tile_stamped_cue_label),
            )
            val stamp = TimecodeEngine.formatYouTubeTimestamp(marker.elapsedMs)
            updateTileUi(active = true, subtitle = getString(R.string.tile_stamped_feedback, stamp))
        }
    }

    private fun updateTileUi(
        active: Boolean,
        subtitle: String,
    ) {
        val tile = qsTile ?: return
        tile.state = if (active) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.label = getString(R.string.tile_drop_cue_label)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = subtitle
        }
        tile.updateTile()
    }

    override fun onDestroy() {
        tileScope.cancel()
        super.onDestroy()
    }
}
