package com.northfield.podmark.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface PodMarkDao {

    @Query("SELECT * FROM shows ORDER BY createdAtEpochMs ASC")
    fun observeShows(): Flow<List<ShowEntity>>

    @Query("SELECT * FROM shows ORDER BY createdAtEpochMs ASC")
    suspend fun getAllShows(): List<ShowEntity>

    @Upsert
    suspend fun upsertShow(show: ShowEntity)

    @Query("SELECT * FROM episodes ORDER BY createdAtEpochMs DESC")
    fun observeEpisodes(): Flow<List<EpisodeEntity>>

    @Query("SELECT * FROM episodes ORDER BY createdAtEpochMs DESC")
    suspend fun getAllEpisodes(): List<EpisodeEntity>

    @Query("SELECT * FROM episodes WHERE id = :episodeId LIMIT 1")
    suspend fun getEpisodeById(episodeId: String): EpisodeEntity?

    @Upsert
    suspend fun upsertEpisode(episode: EpisodeEntity)

    @Query("DELETE FROM episodes WHERE id = :episodeId")
    suspend fun deleteEpisode(episodeId: String)

    @Query("SELECT * FROM cue_markers WHERE episodeId = :episodeId ORDER BY elapsedMs ASC, createdAtEpochMs ASC")
    fun observeCueMarkersForEpisode(episodeId: String): Flow<List<CueMarkerEntity>>

    @Query("SELECT * FROM cue_markers ORDER BY createdAtEpochMs DESC")
    fun observeAllCueMarkers(): Flow<List<CueMarkerEntity>>

    @Query("SELECT * FROM cue_markers ORDER BY createdAtEpochMs DESC")
    suspend fun getAllCueMarkers(): List<CueMarkerEntity>

    @Upsert
    suspend fun upsertCueMarker(marker: CueMarkerEntity)

    @Upsert
    suspend fun upsertCueMarkers(markers: List<CueMarkerEntity>)

    @Query("DELETE FROM cue_markers WHERE id = :markerId")
    suspend fun deleteCueMarker(markerId: String)

    @Query("SELECT * FROM sponsor_scripts ORDER BY isCompleted ASC, id ASC")
    fun observeSponsorScripts(): Flow<List<SponsorScriptEntity>>

    @Query("SELECT * FROM sponsor_scripts")
    suspend fun getAllSponsorScripts(): List<SponsorScriptEntity>

    @Upsert
    suspend fun upsertSponsorScript(script: SponsorScriptEntity)

    @Query("DELETE FROM sponsor_scripts WHERE id = :scriptId")
    suspend fun deleteSponsorScript(scriptId: String)

    @Query("SELECT * FROM thumbnail_experiments ORDER BY id ASC")
    fun observeThumbnailExperiments(): Flow<List<ThumbnailExperimentEntity>>

    @Query("SELECT * FROM thumbnail_experiments")
    suspend fun getAllThumbnailExperiments(): List<ThumbnailExperimentEntity>

    @Upsert
    suspend fun upsertThumbnailExperiment(experiment: ThumbnailExperimentEntity)
}
