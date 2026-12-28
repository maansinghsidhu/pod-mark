package com.northfield.podmark.service

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.northfield.podmark.MainActivity
import com.northfield.podmark.R
import com.northfield.podmark.data.preferences.PodMarkPreferences
import com.northfield.podmark.domain.CueCategory
import com.northfield.podmark.domain.TimecodeEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class RecordingCueService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var tickerJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        ensureChannel()
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int,
    ): Int {
        when (intent?.action) {
            ACTION_STAMP_CHAPTER -> {
                serviceScope.launch {
                    RecordingCueCoordinator.stampCueFromExternalTrigger(
                        context = applicationContext,
                        category = CueCategory.CHAPTER,
                        defaultLabel = getString(R.string.cue_default_chapter),
                    )
                    refreshNotificationNow()
                }
            }
            ACTION_STAMP_RETAKE -> {
                serviceScope.launch {
                    RecordingCueCoordinator.stampCueFromExternalTrigger(
                        context = applicationContext,
                        category = CueCategory.RETAKE,
                        defaultLabel = getString(R.string.cue_default_retake),
                    )
                    refreshNotificationNow()
                }
            }
            ACTION_TOGGLE_PAUSE -> {
                serviceScope.launch {
                    val snap = PodMarkPreferences(applicationContext).getSnapshot()
                    if (snap.recordingActive) {
                        RecordingCueCoordinator.pauseSession(applicationContext)
                    } else {
                        RecordingCueCoordinator.startOrResumeSession(applicationContext)
                    }
                    refreshNotificationNow()
                }
            }
            ACTION_STOP -> {
                serviceScope.launch {
                    RecordingCueCoordinator.stopAndResetSession(applicationContext)
                    stopSelf()
                }
            }
            else -> {
                startForegroundSafe(buildNotification(elapsedMs = 0L, isActive = true))
                startTicker()
            }
        }
        return START_NOT_STICKY
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = serviceScope.launch {
            while (isActive) {
                refreshNotificationNow()
                delay(1000L)
            }
        }
    }

    private suspend fun refreshNotificationNow() {
        val snap = PodMarkPreferences(applicationContext).getSnapshot()
        val elapsed = TimecodeEngine.computeElapsedMs(
            accumulatedMs = snap.accumulatedRecordingMs,
            activeStartEpochMs = snap.recordingStartEpochMs,
            nowEpochMs = System.currentTimeMillis(),
        )
        val notification = buildNotification(elapsedMs = elapsed, isActive = snap.recordingActive)
        if (hasNotificationPermission()) {
            val nm = getSystemService(NotificationManager::class.java)
            nm?.notify(NOTIFICATION_ID, notification)
        }
    }

    private fun startForegroundSafe(notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun buildNotification(
        elapsedMs: Long,
        isActive: Boolean,
    ): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPending = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val chapterPending = servicePendingIntent(1, ACTION_STAMP_CHAPTER)
        val retakePending = servicePendingIntent(2, ACTION_STAMP_RETAKE)
        val pausePending = servicePendingIntent(3, ACTION_TOGGLE_PAUSE)

        val formatted = TimecodeEngine.formatStudioClock(elapsedMs)
        val statusText = if (isActive) {
            getString(R.string.notification_recording_live, formatted)
        } else {
            getString(R.string.notification_recording_paused, formatted)
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_tile_cue)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(statusText)
            .setContentIntent(contentPending)
            .setOngoing(isActive)
            .setOnlyAlertOnce(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setCategory(NotificationCompat.CATEGORY_TRANSPORT)
            .addAction(
                R.drawable.ic_tile_cue,
                getString(R.string.notification_action_chapter),
                chapterPending,
            )
            .addAction(
                R.drawable.ic_tile_sponsor,
                getString(R.string.notification_action_retake),
                retakePending,
            )
            .addAction(
                0,
                if (isActive) {
                    getString(R.string.action_pause)
                } else {
                    getString(R.string.action_resume)
                },
                pausePending,
            )
            .build()
    }

    private fun servicePendingIntent(
        requestCode: Int,
        action: String,
    ): PendingIntent {
        val intent = Intent(this, RecordingCueService::class.java).apply {
            this.action = action
        }
        return PendingIntent.getService(
            this,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun ensureChannel() {
        val nm = getSystemService(NotificationManager::class.java) ?: return
        val existing = nm.getNotificationChannel(CHANNEL_ID)
        if (existing == null) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = getString(R.string.notification_channel_desc)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            nm.createNotificationChannel(channel)
        }
    }

    private fun hasNotificationPermission(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    }

    override fun onDestroy() {
        tickerJob?.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val CHANNEL_ID = "podmark_live_cue_channel"
        private const val NOTIFICATION_ID = 5901
        private const val ACTION_STAMP_CHAPTER = "com.northfield.podmark.service.STAMP_CHAPTER"
        private const val ACTION_STAMP_RETAKE = "com.northfield.podmark.service.STAMP_RETAKE"
        private const val ACTION_TOGGLE_PAUSE = "com.northfield.podmark.service.TOGGLE_PAUSE"
        private const val ACTION_STOP = "com.northfield.podmark.service.STOP"

        fun start(context: Context) {
            val intent = Intent(context, RecordingCueService::class.java)
            runCatching { ContextCompat.startForegroundService(context, intent) }
        }

        fun update(context: Context) {
            val intent = Intent(context, RecordingCueService::class.java)
            runCatching { context.startService(intent) }
        }

        fun stop(context: Context) {
            val intent = Intent(context, RecordingCueService::class.java).apply {
                action = ACTION_STOP
            }
            runCatching { context.stopService(intent) }
        }
    }
}
