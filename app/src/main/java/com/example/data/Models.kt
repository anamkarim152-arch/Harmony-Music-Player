package com.example.data

import androidx.compose.runtime.Immutable

@Immutable
data class Song(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val albumId: Long,
    val artistId: Long,
    val durationMs: Long,
    val contentUri: String,
    val artworkUri: String?,
    val trackNumber: Int = 0,
    val year: Int = 0,
    val sizeBytes: Long = 0L,
    val mimeType: String = "",
    val bitrateBps: Int = 0,
    val sampleRateHz: Int = 0,
    val dateAddedSec: Long = 0L,
    val isImported: Boolean = false,
) {
    val formatBadge: String
        get() = when {
            mimeType.contains("flac", ignoreCase = true) -> "FLAC"
            mimeType.contains("wav", ignoreCase = true) || mimeType.contains("x-wav", ignoreCase = true) -> "WAV"
            mimeType.contains("alac", ignoreCase = true) -> "ALAC"
            mimeType.contains("mp4", ignoreCase = true) || mimeType.contains("m4a", ignoreCase = true) -> "AAC"
            mimeType.contains("ogg", ignoreCase = true) || mimeType.contains("opus", ignoreCase = true) -> "OGG"
            mimeType.contains("mpeg", ignoreCase = true) || mimeType.contains("mp3", ignoreCase = true) -> "MP3"
            else -> "AUDIO"
        }

    val isLossless: Boolean
        get() = formatBadge == "FLAC" || formatBadge == "WAV" || formatBadge == "ALAC"

    val formattedDuration: String
        get() = formatTimeMs(durationMs)

    val formattedQuality: String
        get() {
            val parts = mutableListOf(formatBadge)
            if (sampleRateHz > 0) {
                val khz = sampleRateHz / 1000.0
                parts.add(if (khz % 1.0 == 0.0) "${khz.toInt()} kHz" else "%.1f kHz".format(khz))
            }
            if (bitrateBps > 0) {
                parts.add("${bitrateBps / 1000} kbps")
            }
            return parts.joinToString(" · ")
        }
}

@Immutable
data class Album(
    val id: Long,
    val name: String,
    val artist: String,
    val artworkUri: String?,
    val year: Int,
    val songs: List<Song>,
) {
    val songCount: Int get() = songs.size
    val totalDurationMs: Long get() = songs.sumOf { it.durationMs }
}

@Immutable
data class Artist(
    val id: Long,
    val name: String,
    val artworkUri: String?,
    val albumCount: Int,
    val songs: List<Song>,
) {
    val songCount: Int get() = songs.size
}

@Immutable
data class Playlist(
    val id: Long,
    val name: String,
    val description: String,
    val isSystem: Boolean,
    val songs: List<Song>,
    val artworkUri: String?,
) {
    val songCount: Int get() = songs.size
}

@Immutable
data class RankedSong(
    val song: Song,
    val playCount: Int,
    val listenedMs: Long,
    val lastPlayedMs: Long,
)

@Immutable
data class DailyListeningBucket(
    val dayLabel: String,
    val dayStartMs: Long,
    val listenedMinutes: Float,
    val playCount: Int,
)

@Immutable
data class WeeklySummary(
    val weekStartMs: Long,
    val weekEndMs: Long,
    val totalPlays: Int,
    val totalListenedMs: Long,
    val uniqueSongsPlayed: Int,
    val topSongTitle: String?,
    val topSongArtist: String?,
    val topSongArtworkUri: String?,
    val dailyBuckets: List<DailyListeningBucket>,
    val mostPlayedSongs: List<RankedSong>,
)

@Immutable
data class HomeStats(
    val totalTracks: Int = 0,
    val totalScannedFiles: Int = 0,
    val listenedMsLast24h: Long = 0L,
    val totalAlbums: Int = 0,
    val totalArtists: Int = 0,
    val totalPlaysAllTime: Int = 0,
    val totalListenedMsAllTime: Long = 0L,
    val weeklySummary: WeeklySummary? = null,
    val topTracksAllTime: List<RankedSong> = emptyList(),
    val recentlyPlayed: List<Song> = emptyList(),
)

enum class SongSortOrder(val label: String) {
    TITLE("Title"),
    ARTIST("Artist"),
    ALBUM("Album"),
    DATE_ADDED("Recently Added"),
    DURATION("Duration"),
}

enum class AlbumSortOrder(val label: String) {
    NAME("Album"),
    ARTIST("Artist"),
    SONG_COUNT("Most Songs"),
    YEAR("Year"),
}

enum class RepeatModeState {
    OFF, ALL, ONE
}

fun formatTimeMs(ms: Long): String {
    if (ms <= 0L) return "0:00"
    val totalSeconds = ms / 1000L
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0) {
        "%d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%d:%02d".format(minutes, seconds)
    }
}

fun formatDurationReadable(ms: Long): String {
    if (ms < 60_000L) return "< 1m"
    val totalMinutes = ms / 60_000L
    val hours = totalMinutes / 60L
    val mins = totalMinutes % 60L
    return when {
        hours > 0L && mins > 0L -> "${hours}h ${mins}m"
        hours > 0L -> "${hours}h"
        else -> "${mins}m"
    }
}
