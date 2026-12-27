package com.example.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "imported_songs")
data class ImportedSongEntity(
    @PrimaryKey val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val albumId: Long,
    val artistId: Long,
    val durationMs: Long,
    val contentUri: String,
    val artworkUri: String?,
    val mimeType: String,
    val bitrateBps: Int,
    val sampleRateHz: Int,
    val sizeBytes: Long,
    val dateAddedSec: Long,
)

@Entity(
    tableName = "play_events",
    indices = [
        Index(value = ["songId"]),
        Index(value = ["timestampMs"]),
    ],
)
data class PlayEventEntity(
    @PrimaryKey(autoGenerate = true) val eventId: Long = 0L,
    val songId: String,
    val timestampMs: Long,
    val listenedMs: Long,
)

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val description: String = "",
    val isSystem: Boolean = false,
    val createdAtMs: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "playlist_songs",
    primaryKeys = ["playlistId", "songId"],
    indices = [Index(value = ["playlistId"]), Index(value = ["songId"])],
)
data class PlaylistSongCrossRef(
    val playlistId: Long,
    val songId: String,
    val position: Int = 0,
    val addedAtMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "weekly_reports")
data class WeeklyReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val weekStartMs: Long,
    val weekEndMs: Long,
    val totalPlays: Int,
    val totalListenedMs: Long,
    val topSongId: String?,
    val uniqueSongsPlayed: Int,
    val generatedAtMs: Long,
)

data class SongPlayAggregate(
    val songId: String,
    val playCount: Int,
    val totalListenedMs: Long,
    val lastPlayedMs: Long,
)

data class RecentSongRow(
    val songId: String,
    val lastPlayedMs: Long,
)
