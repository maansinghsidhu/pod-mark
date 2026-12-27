package com.northfield.podmark.domain

import java.util.Locale

object TimecodeEngine {

    private const val MILLIS_PER_SECOND = 1000L
    private const val SECONDS_PER_MINUTE = 60L
    private const val MINUTES_PER_HOUR = 60L
    private const val SECONDS_PER_HOUR = 3600L

    fun computeElapsedMs(
        accumulatedMs: Long,
        activeStartEpochMs: Long?,
        nowEpochMs: Long,
    ): Long {
        val base = accumulatedMs.coerceAtLeast(0L)
        if (activeStartEpochMs == null) return base
        val delta = (nowEpochMs - activeStartEpochMs).coerceAtLeast(0L)
        return base + delta
    }

    fun formatStudioClock(elapsedMs: Long): String {
        val safe = elapsedMs.coerceAtLeast(0L)
        val totalSeconds = safe / MILLIS_PER_SECOND
        val tenths = (safe % MILLIS_PER_SECOND) / 100L
        val hours = totalSeconds / SECONDS_PER_HOUR
        val minutes = (totalSeconds % SECONDS_PER_HOUR) / SECONDS_PER_MINUTE
        val seconds = totalSeconds % SECONDS_PER_MINUTE
        return String.format(Locale.US, "%02d:%02d:%02d.%d", hours, minutes, seconds, tenths)
    }

    fun formatYouTubeTimestamp(
        elapsedMs: Long,
        totalDurationMs: Long = elapsedMs,
    ): String {
        val safeSeconds = (elapsedMs.coerceAtLeast(0L) / MILLIS_PER_SECOND)
        val totalHours = (totalDurationMs.coerceAtLeast(elapsedMs) / MILLIS_PER_SECOND) / SECONDS_PER_HOUR
        val hours = safeSeconds / SECONDS_PER_HOUR
        val minutes = (safeSeconds % SECONDS_PER_HOUR) / SECONDS_PER_MINUTE
        val seconds = safeSeconds % SECONDS_PER_MINUTE
        return if (totalHours > 0L || hours > 0L) {
            String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%02d:%02d", minutes, seconds)
        }
    }

    fun formatEdlTimecode(
        elapsedMs: Long,
        fps: Int = 30,
    ): String {
        val safeMs = elapsedMs.coerceAtLeast(0L)
        val safeFps = fps.coerceIn(1, 120)
        val totalSeconds = safeMs / MILLIS_PER_SECOND
        val remMs = safeMs % MILLIS_PER_SECOND
        val frames = ((remMs * safeFps) / MILLIS_PER_SECOND).coerceIn(0L, (safeFps - 1).toLong())
        val hours = totalSeconds / SECONDS_PER_HOUR
        val minutes = (totalSeconds % SECONDS_PER_HOUR) / SECONDS_PER_MINUTE
        val seconds = totalSeconds % SECONDS_PER_MINUTE
        return String.format(Locale.US, "%02d:%02d:%02d:%02d", hours, minutes, seconds, frames)
    }

    fun formatDurationBadgeFromFraction(fraction: Float): String {
        val clamped = fraction.coerceIn(0f, 1f)
        // Map 0..1 across 0:30 to 2:15:00
        val totalSeconds = (30 + (clamped * 8070f)).toLong()
        return formatYouTubeTimestamp(totalSeconds * MILLIS_PER_SECOND, totalSeconds * MILLIS_PER_SECOND)
    }
}
