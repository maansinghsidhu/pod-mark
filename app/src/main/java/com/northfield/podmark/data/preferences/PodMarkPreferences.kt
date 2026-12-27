package com.northfield.podmark.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.northfield.podmark.domain.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.podMarkDataStore: DataStore<Preferences> by preferencesDataStore(name = "podmark_prefs")

data class StudioPreferencesSnapshot(
    val activeEpisodeId: String = "ep_starter_42",
    val proPreviewEnabled: Boolean = false,
    val dynamicColorEnabled: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val defaultWpm: Int = 145,
    val recordingActive: Boolean = false,
    val recordingStartEpochMs: Long? = null,
    val accumulatedRecordingMs: Long = 0L,
    val lastSyncEpochMs: Long = 0L,
)

class PodMarkPreferences(context: Context) {

    private val dataStore = context.applicationContext.podMarkDataStore

    val snapshotFlow: Flow<StudioPreferencesSnapshot> = dataStore.data.map { prefs ->
        StudioPreferencesSnapshot(
            activeEpisodeId = prefs[KEY_ACTIVE_EPISODE_ID] ?: "ep_starter_42",
            proPreviewEnabled = prefs[KEY_PRO_PREVIEW] ?: false,
            dynamicColorEnabled = prefs[KEY_DYNAMIC_COLOR] ?: false,
            themeMode = runCatching {
                ThemeMode.valueOf(prefs[KEY_THEME_MODE] ?: ThemeMode.SYSTEM.name)
            }.getOrDefault(ThemeMode.SYSTEM),
            defaultWpm = prefs[KEY_DEFAULT_WPM] ?: 145,
            recordingActive = prefs[KEY_RECORDING_ACTIVE] ?: false,
            recordingStartEpochMs = prefs[KEY_RECORDING_START_MS]?.takeIf { it > 0L },
            accumulatedRecordingMs = prefs[KEY_ACCUMULATED_MS] ?: 0L,
            lastSyncEpochMs = prefs[KEY_LAST_SYNC_MS] ?: 0L,
        )
    }

    suspend fun getSnapshot(): StudioPreferencesSnapshot = withContext(Dispatchers.IO) {
        snapshotFlow.first()
    }

    suspend fun setActiveEpisodeId(episodeId: String) = withContext(Dispatchers.IO) {
        dataStore.edit { it[KEY_ACTIVE_EPISODE_ID] = episodeId }
    }

    suspend fun setProPreviewEnabled(enabled: Boolean) = withContext(Dispatchers.IO) {
        dataStore.edit { it[KEY_PRO_PREVIEW] = enabled }
    }

    suspend fun setDynamicColorEnabled(enabled: Boolean) = withContext(Dispatchers.IO) {
        dataStore.edit { it[KEY_DYNAMIC_COLOR] = enabled }
    }

    suspend fun setThemeMode(mode: ThemeMode) = withContext(Dispatchers.IO) {
        dataStore.edit { it[KEY_THEME_MODE] = mode.name }
    }

    suspend fun setDefaultWpm(wpm: Int) = withContext(Dispatchers.IO) {
        dataStore.edit { it[KEY_DEFAULT_WPM] = wpm.coerceIn(90, 220) }
    }

    suspend fun setRecordingClockState(
        active: Boolean,
        startEpochMs: Long?,
        accumulatedMs: Long,
    ) = withContext(Dispatchers.IO) {
        dataStore.edit { prefs ->
            prefs[KEY_RECORDING_ACTIVE] = active
            prefs[KEY_RECORDING_START_MS] = startEpochMs ?: -1L
            prefs[KEY_ACCUMULATED_MS] = accumulatedMs.coerceAtLeast(0L)
        }
    }

    suspend fun setLastSyncEpochMs(epochMs: Long) = withContext(Dispatchers.IO) {
        dataStore.edit { it[KEY_LAST_SYNC_MS] = epochMs }
    }

    private companion object {
        val KEY_ACTIVE_EPISODE_ID = stringPreferencesKey("active_episode_id")
        val KEY_PRO_PREVIEW = booleanPreferencesKey("pro_preview_enabled")
        val KEY_DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color_enabled")
        val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        val KEY_DEFAULT_WPM = intPreferencesKey("default_wpm")
        val KEY_RECORDING_ACTIVE = booleanPreferencesKey("recording_active")
        val KEY_RECORDING_START_MS = longPreferencesKey("recording_start_ms")
        val KEY_ACCUMULATED_MS = longPreferencesKey("accumulated_ms")
        val KEY_LAST_SYNC_MS = longPreferencesKey("last_sync_ms")
    }
}
