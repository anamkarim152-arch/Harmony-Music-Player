package com.example.data

import android.net.Uri
import com.example.data.db.HarmonyDao
import com.example.data.db.ImportedSongEntity
import com.example.data.db.PlayEventEntity
import com.example.data.db.PlaylistEntity
import com.example.data.db.PlaylistSongCrossRef
import com.example.data.db.WeeklyReportEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MusicRepository(
    private val dao: HarmonyDao,
    private val scanner: MediaStoreScanner,
) {
    private val _mediaStoreSongs = MutableStateFlow<List<Song>>(emptyList())
    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val sevenDaysMs: Long = 7L * 24L * 60L * 60L * 1000L
    private val oneDayMs: Long = 24L * 60L * 60L * 1000L
    private val weekStartMsFlow = MutableStateFlow(System.currentTimeMillis() - sevenDaysMs)
    private val dayStartMsFlow = MutableStateFlow(System.currentTimeMillis() - oneDayMs)
    private val scannedFilesCountFlow = MutableStateFlow(0)

    val allSongs: Flow<List<Song>> = combine(
        _mediaStoreSongs,
        dao.observeImportedSongs(),
    ) { msSongs, imported ->
        scannedFilesCountFlow.value = msSongs.size + imported.size
        val importedMapped = imported.map { it.toDomain() }
        (msSongs + importedMapped).distinctBy { it.id }
    }.flowOn(Dispatchers.Default)

    val allAlbums: Flow<List<Album>> = allSongs.map { songs ->
        songs.groupBy { it.albumId }
            .map { (albumId, trackList) ->
                val sortedTracks = trackList.sortedWith(
                    compareBy<Song> { if (it.trackNumber > 0) it.trackNumber else Int.MAX_VALUE }
                        .thenBy { it.title.lowercase() }
                )
                val first = sortedTracks.first()
                Album(
                    id = albumId,
                    name = first.album,
                    artist = first.artist,
                    artworkUri = sortedTracks.firstOrNull { it.artworkUri != null }?.artworkUri,
                    year = sortedTracks.maxOfOrNull { it.year } ?: 0,
                    songs = sortedTracks,
                )
            }
            .sortedBy { it.name.lowercase() }
    }.flowOn(Dispatchers.Default)

    val allArtists: Flow<List<Artist>> = allSongs.map { songs ->
        songs.groupBy { it.artist.lowercase() }
            .map { (_, trackList) ->
                val sortedTracks = trackList.sortedBy { it.title.lowercase() }
                val first = sortedTracks.first()
                Artist(
                    id = first.artistId,
                    name = first.artist,
                    artworkUri = sortedTracks.firstOrNull { it.artworkUri != null }?.artworkUri,
                    albumCount = sortedTracks.map { it.albumId }.distinct().size,
                    songs = sortedTracks,
                )
            }
            .sortedBy { it.name.lowercase() }
    }.flowOn(Dispatchers.Default)

    val playlists: Flow<List<Playlist>> = combine(
        dao.observePlaylists(),
        dao.observeAllPlaylistRefs(),
        allSongs,
    ) { entities, refs, songs ->
        val songMap = songs.associateBy { it.id }
        val refsByPlaylist = refs.groupBy { it.playlistId }
        entities.map { entity ->
            val trackList = refsByPlaylist[entity.id].orEmpty()
                .mapNotNull { songMap[it.songId] }
            Playlist(
                id = entity.id,
                name = entity.name,
                description = entity.description,
                isSystem = entity.isSystem,
                songs = trackList,
                artworkUri = trackList.firstOrNull { it.artworkUri != null }?.artworkUri,
            )
        }
    }.flowOn(Dispatchers.Default)

    val favoriteSongIds: Flow<Set<String>> = combine(
        dao.observePlaylists(),
        dao.observeAllPlaylistRefs(),
    ) { playlists, refs ->
        val favId = playlists.firstOrNull { it.isSystem && it.name == FAVORITES_PLAYLIST_NAME }?.id
            ?: return@combine emptySet()
        refs.filter { it.playlistId == favId }.map { it.songId }.toSet()
    }

    val weeklyReports: Flow<List<WeeklyReportEntity>> = dao.observeWeeklyReports()

    @OptIn(ExperimentalCoroutinesApi::class)
    private val listenedLast24hFlow: Flow<Long> = dayStartMsFlow.flatMapLatest { sinceMs ->
        dao.observeListenedMsSince(sinceMs)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private val weeklySummaryFlow: Flow<WeeklySummary> = weekStartMsFlow.flatMapLatest { sinceMs ->
        combine(
            allSongs,
            dao.observePlayEventsSince(sinceMs),
            dao.observeTopTracksSince(sinceMs, 15),
        ) { songs, events7d, top7d ->
            buildWeeklySummary(songs, events7d, top7d)
        }
    }.flowOn(Dispatchers.Default)

    val homeStats: Flow<HomeStats> = combine(
        allSongs,
        scannedFilesCountFlow,
        listenedLast24hFlow,
        dao.observeTotalPlayCount(),
        dao.observeTotalListenedMs(),
    ) { songs, scannedFiles, listened24h, totalPlays, totalListenedMs ->
        val albumCount = songs.map { it.albumId }.distinct().size
        val artistCount = songs.map { it.artist.lowercase() }.distinct().size
        HomeStats(
            totalTracks = songs.size,
            totalScannedFiles = scannedFiles,
            listenedMsLast24h = listened24h,
            totalAlbums = albumCount,
            totalArtists = artistCount,
            totalPlaysAllTime = totalPlays,
            totalListenedMsAllTime = totalListenedMs,
        )
    }.combine(
        combine(
            weeklySummaryFlow,
            dao.observeTopTracksAllTime(20),
            dao.observeRecentlyPlayed(20),
            allSongs,
        ) { weekly, topAll, recentRows, songs ->
            val songMap = songs.associateBy { it.id }
            val topRanked = topAll.mapNotNull { row ->
                songMap[row.songId]?.let { song ->
                    RankedSong(
                        song = song,
                        playCount = row.playCount,
                        listenedMs = row.totalListenedMs,
                        lastPlayedMs = row.lastPlayedMs,
                    )
                }
            }
            val recentSongs = recentRows.mapNotNull { songMap[it.songId] }
            Triple(weekly, topRanked, recentSongs)
        }
    ) { base, (weekly, topRanked, recentSongs) ->
        base.copy(
            weeklySummary = weekly,
            topTracksAllTime = topRanked,
            recentlyPlayed = recentSongs,
        )
    }.flowOn(Dispatchers.Default)

    suspend fun ensureDefaultPlaylists() {
        val existing = dao.getSystemPlaylistByName(FAVORITES_PLAYLIST_NAME)
        if (existing == null) {
            dao.insertPlaylist(
                PlaylistEntity(
                    name = FAVORITES_PLAYLIST_NAME,
                    description = "Songs you love most",
                    isSystem = true,
                )
            )
        }
    }

    suspend fun scanLibrary() {
        _isScanning.value = true
        try {
            val now = System.currentTimeMillis()
            weekStartMsFlow.value = now - sevenDaysMs
            dayStartMsFlow.value = now - oneDayMs
            _mediaStoreSongs.value = scanner.scanDeviceAudio()
            generateWeeklyReportIfDue()
        } finally {
            _isScanning.value = false
        }
    }

    suspend fun importAudioUris(uris: List<Uri>): Int {
        var added = 0
        for (uri in uris) {
            val entity = scanner.extractImportedSong(uri)
            if (entity != null) {
                dao.insertImportedSong(entity)
                added++
            }
        }
        return added
    }

    suspend fun recordPlayEvent(songId: String, listenedMs: Long) {
        if (songId.isBlank()) return
        val now = System.currentTimeMillis()
        dao.insertPlayEvent(
            PlayEventEntity(
                songId = songId,
                timestampMs = now,
                listenedMs = listenedMs.coerceAtLeast(1_000L),
            )
        )
        dayStartMsFlow.value = now - oneDayMs
        weekStartMsFlow.value = now - sevenDaysMs
        generateWeeklyReportIfDue()
    }

    suspend fun toggleFavorite(songId: String) {
        ensureDefaultPlaylists()
        val fav = dao.getSystemPlaylistByName(FAVORITES_PLAYLIST_NAME) ?: return
        pendingFavToggle(fav.id, songId)
    }

    private val currentFavoriteIdsCache = mutableSetOf<String>()
    fun syncFavoriteCache(ids: Set<String>) {
        currentFavoriteIdsCache.clear()
        currentFavoriteIdsCache.addAll(ids)
    }

    private suspend fun pendingFavToggle(playlistId: Long, songId: String) {
        if (currentFavoriteIdsCache.contains(songId)) {
            dao.removeSongFromPlaylist(playlistId, songId)
            currentFavoriteIdsCache.remove(songId)
        } else {
            dao.addSongToPlaylist(
                PlaylistSongCrossRef(
                    playlistId = playlistId,
                    songId = songId,
                    position = currentFavoriteIdsCache.size,
                )
            )
            currentFavoriteIdsCache.add(songId)
        }
    }

    suspend fun createPlaylist(name: String, description: String = ""): Long {
        return dao.insertPlaylist(
            PlaylistEntity(
                name = name.trim(),
                description = description.trim(),
                isSystem = false,
            )
        )
    }

    suspend fun deletePlaylist(playlistId: Long) {
        dao.clearPlaylistRefs(playlistId)
        dao.deletePlaylist(playlistId)
    }

    suspend fun addSongToPlaylist(playlistId: Long, songId: String) {
        dao.addSongToPlaylist(
            PlaylistSongCrossRef(
                playlistId = playlistId,
                songId = songId,
            )
        )
    }

    suspend fun removeSongFromPlaylist(playlistId: Long, songId: String) {
        dao.removeSongFromPlaylist(playlistId, songId)
    }

    private suspend fun generateWeeklyReportIfDue() {
        val now = System.currentTimeMillis()
        val lastEnd = dao.getLatestWeeklyReportEndMs()
        if (lastEnd != null && now - lastEnd < sevenDaysMs) return

        val start = now - sevenDaysMs
        val events = dao.getPlayEventsBetween(start, now)
        if (events.isEmpty()) return

        val grouped = events.groupBy { it.songId }
        val topSongId = grouped.maxByOrNull { it.value.size }?.key
        val totalListened = events.sumOf { it.listenedMs }

        dao.insertWeeklyReport(
            WeeklyReportEntity(
                weekStartMs = start,
                weekEndMs = now,
                totalPlays = events.size,
                totalListenedMs = totalListened,
                topSongId = topSongId,
                uniqueSongsPlayed = grouped.size,
                generatedAtMs = now,
            )
        )
    }

    private fun buildWeeklySummary(
        songs: List<Song>,
        events7d: List<PlayEventEntity>,
        top7d: List<com.example.data.db.SongPlayAggregate>,
    ): WeeklySummary {
        val now = System.currentTimeMillis()
        val weekStart = now - sevenDaysMs
        val songMap = songs.associateBy { it.id }

        val mostPlayed = top7d.mapNotNull { agg ->
            songMap[agg.songId]?.let { song ->
                RankedSong(
                    song = song,
                    playCount = agg.playCount,
                    listenedMs = agg.totalListenedMs,
                    lastPlayedMs = agg.lastPlayedMs,
                )
            }
        }

        val dayFormatter = SimpleDateFormat("EEE", Locale.getDefault())
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, -6)
        }
        val buckets = (0 until 7).map { _ ->
            val start = cal.timeInMillis
            cal.add(Calendar.DAY_OF_YEAR, 1)
            val end = cal.timeInMillis
            val dayEvents = events7d.filter { it.timestampMs in start until end }
            DailyListeningBucket(
                dayLabel = dayFormatter.format(Date(start)).take(2),
                dayStartMs = start,
                listenedMinutes = dayEvents.sumOf { it.listenedMs } / 60_000f,
                playCount = dayEvents.size,
            )
        }

        val top = mostPlayed.firstOrNull()
        return WeeklySummary(
            weekStartMs = weekStart,
            weekEndMs = now,
            totalPlays = events7d.size,
            totalListenedMs = events7d.sumOf { it.listenedMs },
            uniqueSongsPlayed = events7d.map { it.songId }.distinct().size,
            topSongTitle = top?.song?.title,
            topSongArtist = top?.song?.artist,
            topSongArtworkUri = top?.song?.artworkUri,
            dailyBuckets = buckets,
            mostPlayedSongs = mostPlayed,
        )
    }

    private fun ImportedSongEntity.toDomain(): Song = Song(
        id = id,
        title = title,
        artist = artist,
        album = album,
        albumId = albumId,
        artistId = artistId,
        durationMs = durationMs,
        contentUri = contentUri,
        artworkUri = artworkUri,
        mimeType = mimeType,
        bitrateBps = bitrateBps,
        sampleRateHz = sampleRateHz,
        sizeBytes = sizeBytes,
        dateAddedSec = dateAddedSec,
        isImported = true,
    )

    companion object {
        const val FAVORITES_PLAYLIST_NAME = "Favorites"
    }
}
