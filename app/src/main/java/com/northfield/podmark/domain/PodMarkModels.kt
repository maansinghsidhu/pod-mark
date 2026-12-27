package com.northfield.podmark.domain

import kotlinx.serialization.Serializable

enum class CueCategory(val shortCode: String) {
    CHAPTER("CH"),
    RETAKE("RTK"),
    BROLL("BRL"),
    SPONSOR("SPN"),
    HOOK("HOK"),
    CUT("CUT"),
}

@Serializable
data class CueMarker(
    val id: String,
    val episodeId: String,
    val elapsedMs: Long,
    val category: CueCategory,
    val label: String,
    val note: String = "",
    val createdAtEpochMs: Long = 0L,
    val synced: Boolean = false,
)

@Serializable
data class PodcastShow(
    val id: String,
    val name: String,
    val hostName: String = "",
    val defaultWpm: Int = 145,
    val createdAtEpochMs: Long = 0L,
)

@Serializable
data class Episode(
    val id: String,
    val showId: String,
    val title: String,
    val createdAtEpochMs: Long = 0L,
    val durationMs: Long = 0L,
    val notes: String = "",
)

@Serializable
data class SponsorScript(
    val id: String,
    val sponsorName: String,
    val title: String,
    val bodyText: String,
    val targetSeconds: Int = 60,
    val targetWpm: Int = 145,
    val airDateEpochMs: Long? = null,
    val isCompleted: Boolean = false,
    val actualSeconds: Int? = null,
)

@Serializable
data class ThumbnailExperiment(
    val id: String,
    val titleA: String,
    val titleB: String,
    val imageUriA: String? = null,
    val imageUriB: String? = null,
    val durationBadgeText: String = "14:28",
    val badgeScrubFraction: Float = 0.85f,
    val showTvOverscan: Boolean = true,
    val aiCritiqueSummary: String = "",
)

enum class AppTier {
    FREE,
    PRO,
}

enum class ProPlanType(val productId: String) {
    MONTHLY("podmark_pro_monthly"),
    YEARLY("podmark_pro_yearly"),
    LIFETIME("podmark_pro_lifetime"),
}

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

enum class StudioTab {
    CUE_DECK,
    SPONSOR,
    THUMB_AB,
    STUDIO,
}
