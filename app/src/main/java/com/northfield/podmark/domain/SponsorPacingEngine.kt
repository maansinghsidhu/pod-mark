package com.northfield.podmark.domain

import kotlin.math.roundToInt

enum class PaceStatus {
    READY,
    ON_PACE,
    RUSHING,
    FALLING_BEHIND,
    OVER_TIME,
}

data class SponsorPaceMetrics(
    val wordCount: Int,
    val estimatedSecondsAtTargetWpm: Int,
    val targetSeconds: Int,
    val elapsedSeconds: Float,
    val remainingSeconds: Float,
    val progressFraction: Float,
    val expectedWordsAtElapsed: Int,
    val paceDeltaWords: Int,
    val status: PaceStatus,
)

object SponsorPacingEngine {

    private val whitespaceRegex = Regex("\\s+")

    fun countWords(script: String): Int {
        val trimmed = script.trim()
        if (trimmed.isEmpty()) return 0
        return trimmed.split(whitespaceRegex).count { it.isNotBlank() }
    }

    fun estimateDurationSeconds(
        wordCount: Int,
        targetWpm: Int,
    ): Int {
        if (wordCount <= 0) return 0
        val safeWpm = targetWpm.coerceIn(60, 260)
        return ((wordCount.toFloat() / safeWpm.toFloat()) * 60f).roundToInt()
    }

    fun computePaceMetrics(
        script: String,
        targetSeconds: Int,
        elapsedMs: Long,
        targetWpm: Int,
        isRunning: Boolean,
    ): SponsorPaceMetrics {
        val safeTargetSec = targetSeconds.coerceIn(10, 300)
        val safeWpm = targetWpm.coerceIn(80, 240)
        val words = countWords(script)
        val estSec = estimateDurationSeconds(words, safeWpm)
        val elapsedSec = (elapsedMs.coerceAtLeast(0L) / 1000f)
        val remainingSec = (safeTargetSec.toFloat() - elapsedSec)
        val progress = (elapsedSec / safeTargetSec.toFloat()).coerceIn(0f, 1.25f)
        val wordsPerSec = safeWpm / 60f
        val expectedWords = (elapsedSec * wordsPerSec).roundToInt().coerceAtMost(words)
        val recommendedTotalWords = (safeTargetSec * wordsPerSec).roundToInt()
        val deltaWords = words - recommendedTotalWords

        val status = when {
            elapsedSec > safeTargetSec -> PaceStatus.OVER_TIME
            !isRunning && elapsedMs == 0L -> PaceStatus.READY
            deltaWords > 15 -> PaceStatus.FALLING_BEHIND
            deltaWords < -15 -> PaceStatus.RUSHING
            else -> PaceStatus.ON_PACE
        }

        return SponsorPaceMetrics(
            wordCount = words,
            estimatedSecondsAtTargetWpm = estSec,
            targetSeconds = safeTargetSec,
            elapsedSeconds = elapsedSec,
            remainingSeconds = remainingSec,
            progressFraction = progress,
            expectedWordsAtElapsed = expectedWords,
            paceDeltaWords = deltaWords,
            status = status,
        )
    }
}
