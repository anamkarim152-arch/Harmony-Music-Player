package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ImportedSongEntity::class,
        PlayEventEntity::class,
        PlaylistEntity::class,
        PlaylistSongCrossRef::class,
        WeeklyReportEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class HarmonyDatabase : RoomDatabase() {
    abstract fun harmonyDao(): HarmonyDao

    companion object {
        @Volatile
        private var instance: HarmonyDatabase? = null

        fun getInstance(context: Context): HarmonyDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    HarmonyDatabase::class.java,
                    "harmony_music.db",
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also {
                    instance = it
                }
            }
        }
    }
}
