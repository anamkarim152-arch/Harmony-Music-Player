package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HarmonyDao {

    // Imported SAF songs
    @Query("SELECT * FROM imported_songs ORDER BY dateAddedSec DESC")
    fun observeImportedSongs(): Flow<List<ImportedSongEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertImportedSong(song: ImportedSongEntity)

    @Query("DELETE FROM imported_songs WHERE id = :songId")
    suspend fun deleteImportedSong(songId: String)

    // Play events & Statistics
    @Insert
    suspend fun insertPlayEvent(event: PlayEventEntity)

    @Query("SELECT COUNT(*) FROM play_events")
    fun observeTotalPlayCount(): Flow<Int>

    @Query("SELECT COALESCE(SUM(listenedMs), 0) FROM play_events")
    fun observeTotalListenedMs(): Flow<Long>

    @Query("SELECT COALESCE(SUM(listenedMs), 0) FROM play_events WHERE timestampMs >= :sinceMs")
    fun observeListenedMsSince(sinceMs: Long): Flow<Long>

    @Query(
        """
        SELECT songId, COUNT(*) AS playCount, COALESCE(SUM(listenedMs), 0) AS totalListenedMs, MAX(timestampMs) AS lastPlayedMs
        FROM play_events
        GROUP BY songId
        ORDER BY playCount DESC, totalListenedMs DESC
        LIMIT :limit
        """
    )
    fun observeTopTracksAllTime(limit: Int = 20): Flow<List<SongPlayAggregate>>

    @Query(
        """
        SELECT songId, COUNT(*) AS playCount, COALESCE(SUM(listenedMs), 0) AS totalListenedMs, MAX(timestampMs) AS lastPlayedMs
        FROM play_events
        WHERE timestampMs >= :sinceMs
        GROUP BY songId
        ORDER BY playCount DESC, totalListenedMs DESC
        LIMIT :limit
        """
    )
    fun observeTopTracksSince(sinceMs: Long, limit: Int = 20): Flow<List<SongPlayAggregate>>

    @Query("SELECT * FROM play_events WHERE timestampMs >= :sinceMs ORDER BY timestampMs DESC")
    fun observePlayEventsSince(sinceMs: Long): Flow<List<PlayEventEntity>>

    @Query(
        """
        SELECT songId, MAX(timestampMs) AS lastPlayedMs
        FROM play_events
        GROUP BY songId
        ORDER BY lastPlayedMs DESC
        LIMIT :limit
        """
    )
    fun observeRecentlyPlayed(limit: Int = 25): Flow<List<RecentSongRow>>

    @Query("SELECT * FROM play_events WHERE timestampMs >= :startMs AND timestampMs < :endMs")
    suspend fun getPlayEventsBetween(startMs: Long, endMs: Long): List<PlayEventEntity>

    // Weekly reports
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeeklyReport(report: WeeklyReportEntity)

    @Query("SELECT * FROM weekly_reports ORDER BY weekEndMs DESC LIMIT 12")
    fun observeWeeklyReports(): Flow<List<WeeklyReportEntity>>

    @Query("SELECT MAX(weekEndMs) FROM weekly_reports")
    suspend fun getLatestWeeklyReportEndMs(): Long?

    // Playlists
    @Query("SELECT * FROM playlists ORDER BY isSystem DESC, createdAtMs ASC")
    fun observePlaylists(): Flow<List<PlaylistEntity>>

    @Query("SELECT * FROM playlist_songs ORDER BY playlistId ASC, position ASC, addedAtMs DESC")
    fun observeAllPlaylistRefs(): Flow<List<PlaylistSongCrossRef>>

    @Query("SELECT * FROM playlists WHERE isSystem = 1 AND name = :name LIMIT 1")
    suspend fun getSystemPlaylistByName(name: String): PlaylistEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylist(playlist: PlaylistEntity): Long

    @Query("DELETE FROM playlists WHERE id = :playlistId AND isSystem = 0")
    suspend fun deletePlaylist(playlistId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addSongToPlaylist(ref: PlaylistSongCrossRef)

    @Query("DELETE FROM playlist_songs WHERE playlistId = :playlistId AND songId = :songId")
    suspend fun removeSongFromPlaylist(playlistId: Long, songId: String)

    @Query("DELETE FROM playlist_songs WHERE playlistId = :playlistId")
    suspend fun clearPlaylistRefs(playlistId: Long)
}
