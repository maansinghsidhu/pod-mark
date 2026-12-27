package com.northfield.podmark.data

import com.northfield.podmark.data.local.PodMarkDao
import com.northfield.podmark.data.local.toDomain
import com.northfield.podmark.data.local.toEntity
import com.northfield.podmark.domain.CueCategory
import com.northfield.podmark.domain.CueMarker
import com.northfield.podmark.domain.Episode
import com.northfield.podmark.domain.PodcastShow
import com.northfield.podmark.domain.SponsorScript
import com.northfield.podmark.domain.ThumbnailExperiment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class PodMarkRepository(private val dao: PodMarkDao) {

    val showsFlow: Flow<List<PodcastShow>> = dao.observeShows().map { list ->
        list.map { it.toDomain() }
    }

    val episodesFlow: Flow<List<Episode>> = dao.observeEpisodes().map { list ->
        list.map { it.toDomain() }
    }

    val allCueMarkersFlow: Flow<List<CueMarker>> = dao.observeAllCueMarkers().map { list ->
        list.map { it.toDomain() }
    }

    val sponsorScriptsFlow: Flow<List<SponsorScript>> = dao.observeSponsorScripts().map { list ->
        list.map { it.toDomain() }
    }

    val thumbnailExperimentsFlow: Flow<List<ThumbnailExperiment>> =
        dao.observeThumbnailExperiments().map { list -> list.map { it.toDomain() } }

    fun observeCuesForEpisode(episodeId: String): Flow<List<CueMarker>> =
        dao.observeCueMarkersForEpisode(episodeId).map { list -> list.map { it.toDomain() } }

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        val existingShows = dao.getAllShows()
        if (existingShows.isNotEmpty()) return@withContext

        val now = System.currentTimeMillis()
        val show = PodcastShow(
            id = "show_default",
            name = "Northfield Creator Lab",
            hostName = "Studio Host",
            defaultWpm = 145,
            createdAtEpochMs = now,
        )
        val episode = Episode(
            id = "ep_starter_42",
            showId = show.id,
            title = "Ep. 42 — Creator Gear & Audio Workflows",
            createdAtEpochMs = now,
            durationMs = 1_450_000L,
            notes = "Live studio session ready for cue stamping.",
        )
        val starterCues = listOf(
            CueMarker(
                id = "cue_seed_1",
                episodeId = episode.id,
                elapsedMs = 0L,
                category = CueCategory.CHAPTER,
                label = "Cold Open & Studio Rig Overview",
                createdAtEpochMs = now,
            ),
            CueMarker(
                id = "cue_seed_2",
                episodeId = episode.id,
                elapsedMs = 195_000L,
                category = CueCategory.CHAPTER,
                label = "Dynamic Mic Preamp Gain Test",
                createdAtEpochMs = now + 1,
            ),
            CueMarker(
                id = "cue_seed_3",
                episodeId = episode.id,
                elapsedMs = 480_000L,
                category = CueCategory.SPONSOR,
                label = "Mid-Roll Sponsor Read Slot",
                createdAtEpochMs = now + 2,
            ),
        )
        val starterScripts = listOf(
            SponsorScript(
                id = "sp_seed_1",
                sponsorName = "WaveDesk Audio",
                title = "60s Acoustic Desk Integration",
                bodyText = "Today's episode is supported by WaveDesk Audio. If you record in a spare " +
                    "bedroom or live studio, WaveDesk mounts a broadcast boom arm and acoustic " +
                    "isolation panel directly onto your desk rail without tools. Listeners save " +
                    "twenty percent at wavedesk.example using code PODMARK at checkout.",
                targetSeconds = 45,
                targetWpm = 145,
            ),
            SponsorScript(
                id = "sp_seed_2",
                sponsorName = "CloudTape Hosting",
                title = "30s RSS & Chapters Ad",
                bodyText = "Publish lossless podcast audio with instant Podcasting 2.0 JSON chapters " +
                    "via CloudTape Hosting. Start your first show free today.",
                targetSeconds = 30,
                targetWpm = 150,
            ),
        )
        val starterExperiment = ThumbnailExperiment(
            id = "thumb_default",
            titleA = "Why Your Podcast Audio Sounds Thin (Fix in 3 Mins)",
            titleB = "3 Mic Placement Mistakes Ruining Your Podcast Audio",
            durationBadgeText = "14:28",
            badgeScrubFraction = 0.84f,
            showTvOverscan = true,
        )

        dao.upsertShow(show.toEntity())
        dao.upsertEpisode(episode.toEntity())
        dao.upsertCueMarkers(starterCues.map { it.toEntity() })
        starterScripts.forEach { dao.upsertSponsorScript(it.toEntity()) }
        dao.upsertThumbnailExperiment(starterExperiment.toEntity())
    }

    suspend fun upsertShow(show: PodcastShow) = withContext(Dispatchers.IO) {
        dao.upsertShow(show.toEntity())
    }

    suspend fun upsertEpisode(episode: Episode) = withContext(Dispatchers.IO) {
        dao.upsertEpisode(episode.toEntity())
    }

    suspend fun deleteEpisode(episodeId: String) = withContext(Dispatchers.IO) {
        dao.deleteEpisode(episodeId)
    }

    suspend fun upsertCueMarker(marker: CueMarker) = withContext(Dispatchers.IO) {
        dao.upsertCueMarker(marker.toEntity())
    }

    suspend fun upsertCueMarkers(markers: List<CueMarker>) = withContext(Dispatchers.IO) {
        dao.upsertCueMarkers(markers.map { it.toEntity() })
    }

    suspend fun deleteCueMarker(markerId: String) = withContext(Dispatchers.IO) {
        dao.deleteCueMarker(markerId)
    }

    suspend fun upsertSponsorScript(script: SponsorScript) = withContext(Dispatchers.IO) {
        dao.upsertSponsorScript(script.toEntity())
    }

    suspend fun deleteSponsorScript(scriptId: String) = withContext(Dispatchers.IO) {
        dao.deleteSponsorScript(scriptId)
    }

    suspend fun upsertThumbnailExperiment(experiment: ThumbnailExperiment) = withContext(Dispatchers.IO) {
        dao.upsertThumbnailExperiment(experiment.toEntity())
    }

    suspend fun updateEpisodeDuration(
        episodeId: String,
        durationMs: Long,
    ) = withContext(Dispatchers.IO) {
        val current = dao.getEpisodeById(episodeId) ?: return@withContext
        if (durationMs > current.durationMs) {
            dao.upsertEpisode(current.copy(durationMs = durationMs))
        }
    }
}
