package com.northfield.podmark.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.northfield.podmark.domain.CueCategory
import com.northfield.podmark.domain.CueMarker
import com.northfield.podmark.domain.Episode
import com.northfield.podmark.domain.PodcastShow
import com.northfield.podmark.domain.SponsorScript
import com.northfield.podmark.domain.ThumbnailExperiment

@Entity(tableName = "shows")
data class ShowEntity(
    @PrimaryKey val id: String,
    val name: String,
    val hostName: String,
    val defaultWpm: Int,
    val createdAtEpochMs: Long,
)

@Entity(
    tableName = "episodes",
    foreignKeys = [
        ForeignKey(
            entity = ShowEntity::class,
            parentColumns = ["id"],
            childColumns = ["showId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("showId")],
)
data class EpisodeEntity(
    @PrimaryKey val id: String,
    val showId: String,
    val title: String,
    val createdAtEpochMs: Long,
    val durationMs: Long,
    val notes: String,
)

@Entity(
    tableName = "cue_markers",
    foreignKeys = [
        ForeignKey(
            entity = EpisodeEntity::class,
            parentColumns = ["id"],
            childColumns = ["episodeId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("episodeId")],
)
data class CueMarkerEntity(
    @PrimaryKey val id: String,
    val episodeId: String,
    val elapsedMs: Long,
    val categoryName: String,
    val label: String,
    val note: String,
    val createdAtEpochMs: Long,
    val synced: Boolean,
)

@Entity(tableName = "sponsor_scripts")
data class SponsorScriptEntity(
    @PrimaryKey val id: String,
    val sponsorName: String,
    val title: String,
    val bodyText: String,
    val targetSeconds: Int,
    val targetWpm: Int,
    val airDateEpochMs: Long?,
    val isCompleted: Boolean,
    val actualSeconds: Int?,
)

@Entity(tableName = "thumbnail_experiments")
data class ThumbnailExperimentEntity(
    @PrimaryKey val id: String,
    val titleA: String,
    val titleB: String,
    val imageUriA: String?,
    val imageUriB: String?,
    val durationBadgeText: String,
    val badgeScrubFraction: Float,
    val showTvOverscan: Boolean,
    val aiCritiqueSummary: String,
)

fun ShowEntity.toDomain(): PodcastShow = PodcastShow(
    id = id,
    name = name,
    hostName = hostName,
    defaultWpm = defaultWpm,
    createdAtEpochMs = createdAtEpochMs,
)

fun PodcastShow.toEntity(): ShowEntity = ShowEntity(
    id = id,
    name = name,
    hostName = hostName,
    defaultWpm = defaultWpm,
    createdAtEpochMs = createdAtEpochMs,
)

fun EpisodeEntity.toDomain(): Episode = Episode(
    id = id,
    showId = showId,
    title = title,
    createdAtEpochMs = createdAtEpochMs,
    durationMs = durationMs,
    notes = notes,
)

fun Episode.toEntity(): EpisodeEntity = EpisodeEntity(
    id = id,
    showId = showId,
    title = title,
    createdAtEpochMs = createdAtEpochMs,
    durationMs = durationMs,
    notes = notes,
)

fun CueMarkerEntity.toDomain(): CueMarker = CueMarker(
    id = id,
    episodeId = episodeId,
    elapsedMs = elapsedMs,
    category = runCatching { CueCategory.valueOf(categoryName) }.getOrDefault(CueCategory.CHAPTER),
    label = label,
    note = note,
    createdAtEpochMs = createdAtEpochMs,
    synced = synced,
)

fun CueMarker.toEntity(): CueMarkerEntity = CueMarkerEntity(
    id = id,
    episodeId = episodeId,
    elapsedMs = elapsedMs,
    categoryName = category.name,
    label = label,
    note = note,
    createdAtEpochMs = createdAtEpochMs,
    synced = synced,
)

fun SponsorScriptEntity.toDomain(): SponsorScript = SponsorScript(
    id = id,
    sponsorName = sponsorName,
    title = title,
    bodyText = bodyText,
    targetSeconds = targetSeconds,
    targetWpm = targetWpm,
    airDateEpochMs = airDateEpochMs,
    isCompleted = isCompleted,
    actualSeconds = actualSeconds,
)

fun SponsorScript.toEntity(): SponsorScriptEntity = SponsorScriptEntity(
    id = id,
    sponsorName = sponsorName,
    title = title,
    bodyText = bodyText,
    targetSeconds = targetSeconds,
    targetWpm = targetWpm,
    airDateEpochMs = airDateEpochMs,
    isCompleted = isCompleted,
    actualSeconds = actualSeconds,
)

fun ThumbnailExperimentEntity.toDomain(): ThumbnailExperiment = ThumbnailExperiment(
    id = id,
    titleA = titleA,
    titleB = titleB,
    imageUriA = imageUriA,
    imageUriB = imageUriB,
    durationBadgeText = durationBadgeText,
    badgeScrubFraction = badgeScrubFraction,
    showTvOverscan = showTvOverscan,
    aiCritiqueSummary = aiCritiqueSummary,
)

fun ThumbnailExperiment.toEntity(): ThumbnailExperimentEntity = ThumbnailExperimentEntity(
    id = id,
    titleA = titleA,
    titleB = titleB,
    imageUriA = imageUriA,
    imageUriB = imageUriB,
    durationBadgeText = durationBadgeText,
    badgeScrubFraction = badgeScrubFraction,
    showTvOverscan = showTvOverscan,
    aiCritiqueSummary = aiCritiqueSummary,
)
