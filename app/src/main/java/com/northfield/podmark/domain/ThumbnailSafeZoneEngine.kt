package com.northfield.podmark.domain

data class TitleAnalysis(
    val charCount: Int,
    val mobileSafeLimit: Int,
    val desktopLimit: Int,
    val exceedsMobileLimit: Boolean,
    val exceedsDesktopLimit: Boolean,
    val mobilePreviewText: String,
    val desktopPreviewText: String,
)

data class SafeZoneAnalysis(
    val badgeOverlapRisk: Boolean,
    val tvOverscanRisk: Boolean,
    val mobileFeedCropRisk: Boolean,
    val badgeWidthFraction: Float,
    val badgeStartX: Float,
    val badgeStartY: Float,
)

object ThumbnailSafeZoneEngine {

    const val MOBILE_SAFE_LIMIT = 50
    const val DESKTOP_SAFE_LIMIT = 70

    fun analyzeTitle(title: String): TitleAnalysis {
        val clean = title.trim()
        val len = clean.length
        val mobilePreview = if (len > MOBILE_SAFE_LIMIT) {
            clean.take(MOBILE_SAFE_LIMIT - 1).trimEnd() + "…"
        } else {
            clean
        }
        val desktopPreview = if (len > DESKTOP_SAFE_LIMIT) {
            clean.take(DESKTOP_SAFE_LIMIT - 1).trimEnd() + "…"
        } else {
            clean
        }
        return TitleAnalysis(
            charCount = len,
            mobileSafeLimit = MOBILE_SAFE_LIMIT,
            desktopLimit = DESKTOP_SAFE_LIMIT,
            exceedsMobileLimit = len > MOBILE_SAFE_LIMIT,
            exceedsDesktopLimit = len > DESKTOP_SAFE_LIMIT,
            mobilePreviewText = mobilePreview,
            desktopPreviewText = desktopPreview,
        )
    }

    fun evaluateSafeZones(
        badgeText: String,
        scrubFraction: Float,
        showTvOverscan: Boolean,
    ): SafeZoneAnalysis {
        val clamped = scrubFraction.coerceIn(0f, 1f)
        val badgeWidth = if (badgeText.length >= 7) 0.22f else 0.16f
        val badgeStartX = (0.96f - badgeWidth - ((1f - clamped) * 0.08f)).coerceIn(0.60f, 0.80f)
        val badgeStartY = 0.81f
        // If user places key badge/focal marker inside bottom-right timestamp occlusion zone or edge overscan
        val badgeOverlap = badgeText.length >= 7 || clamped > 0.72f
        val tvOverscan = showTvOverscan
        val mobileFeedCrop = clamped < 0.20f || clamped > 0.82f
        return SafeZoneAnalysis(
            badgeOverlapRisk = badgeOverlap,
            tvOverscanRisk = tvOverscan,
            mobileFeedCropRisk = mobileFeedCrop,
            badgeWidthFraction = badgeWidth,
            badgeStartX = badgeStartX,
            badgeStartY = badgeStartY,
        )
    }
}
