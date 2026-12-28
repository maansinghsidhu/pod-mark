package com.northfield.podmark.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ShowEntity::class,
        EpisodeEntity::class,
        CueMarkerEntity::class,
        SponsorScriptEntity::class,
        ThumbnailExperimentEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class PodMarkDatabase : RoomDatabase() {
    abstract fun podMarkDao(): PodMarkDao

    companion object {
        @Volatile
        private var instance: PodMarkDatabase? = null

        fun getInstance(context: Context): PodMarkDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    PodMarkDatabase::class.java,
                    "podmark_studio.db",
                ).build().also { instance = it }
            }
        }
    }
}
