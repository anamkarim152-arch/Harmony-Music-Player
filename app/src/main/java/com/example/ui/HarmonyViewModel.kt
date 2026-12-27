package com.example.ui

import android.app.Application
import android.content.ComponentName
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.HarmonyApplication
import com.example.data.Album
import com.example.data.AlbumSortOrder
import com.example.data.Artist
import com.example.data.HomeStats
import com.example.data.Playlist
import com.example.data.RepeatModeState
import com.example.data.Song
import com.example.data.SongSortOrder
import com.example.data.db.WeeklyReportEntity
import com.example.playback.HarmonyPlaybackService
import com.example.ui.components.ArtworkColors
import com.example.ui.components.ArtworkPaletteExtractor
import com.example.ui.theme.AppDesignStyle
import com.example.ui.theme.AppThemeMode
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class PrimaryTab {
    HOME, ALBUMS, SONGS, PLAYLISTS
}

sealed interface DetailDestination {
    data class AlbumDetail(val albumId: Long) : DetailDestination
    data class PlaylistDetail(val playlistId: Long) : DetailDestination
    data object TopTracks7Days : DetailDestination
    data object ScreenTime : DetailDestination
    data object RecentlyPlayed : DetailDestination
    data object WeeklyHistory : DetailDestination
    data object Settings : DetailDestination
    data object About : DetailDestination
}

enum class SleepTimerOption(val label: String, val minutes: Int?) {
    OFF("Off", null),
    MIN_15("15 min", 15),
    MIN_30("30 min", 30),
    MIN_45("45 min", 45),
    MIN_60("60 min", 60),
    END_OF_TRACK("End of track", -1),
}

data class PlaybackUiState(
    val currentSong: Song? = null,
    val queue: List<Song> = emptyList(),
    val currentIndex: Int = 0,
    val isPlaying: Boolean = false,
    val durationMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatModeState = RepeatModeState.OFF,
    val artworkColors: ArtworkColors = ArtworkColors(),
    val blurredArtwork: ImageBitmap? = null,
    val sleepTimerRemainingSec: Int? = null,
    val sleepTimerEndOfTrack: Boolean = false,
)

data class LibraryUiState(
    val allSongs: List<Song> = emptyList(),
    val allAlbums: List<Album> = emptyList(),
    val allArtists: List<Artist> = emptyList(),
    val playlists: List<Playlist> = emptyList(),
    val favoriteSongIds: Set<String> = emptySet(),
    val homeStats: HomeStats = HomeStats(),
    val weeklyReports: List<WeeklyReportEntity> = emptyList(),
    val isScanning: Boolean = false,
    val themeMode: AppThemeMode = AppThemeMode.AMOLED,
    val designStyle: AppDesignStyle = AppDesignStyle.MATERIAL_3,
    val decorativeAnimations: Boolean = true,
    val dynamicColor: Boolean = false,
    val songSortOrder: SongSortOrder = SongSortOrder.TITLE,
    val albumSortOrder: AlbumSortOrder = AlbumSortOrder.NAME,
    val hasAudioPermission: Boolean = false,
    val songSearchQuery: String = "",
    val albumSearchQuery: String = "",
    val statusMessage: String? = null,
)

class HarmonyViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as HarmonyApplication
    private val repo = app.container.musicRepository
    private val prefs = app.container.preferencesRepository

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null
    private var progressJob: Job? = null
    private var sleepTimerJob: Job? = null
    private var paletteJob: Job? = null
    private var lastSkipActionMs: Long = 0L
    private var lastPlayToggleMs: Long = 0L

    private val _playbackState = MutableStateFlow(PlaybackUiState())
    val playbackState: StateFlow<PlaybackUiState> = _playbackState.asStateFlow()

    // Dedicated high-frequency progress flow so polling never recomposes the app shell or song lists!
    private val _positionMs = MutableStateFlow(0L)
    val positionMs: StateFlow<Long> = _positionMs.asStateFlow()

    private val _hasAudioPermission = MutableStateFlow(false)
    private val _songSearchQuery = MutableStateFlow("")
    private val _albumSearchQuery = MutableStateFlow("")
    private val _statusMessage = MutableStateFlow<String?>(null)

    private var songMapCache: Map<String, Song> = emptyMap()
    private var lastLoadedArtworkUri: String? = "__init__"

    private val baseLibraryFlow = combine(
        repo.allSongs,
        repo.allAlbums,
        repo.allArtists,
        repo.playlists,
        repo.favoriteSongIds,
    ) { songs, albums, artists, playlists, favorites ->
        songMapCache = songs.associateBy { it.id }
        repo.syncFavoriteCache(favorites)
        BaseLibraryBundle(songs, albums, artists, playlists, favorites)
    }

    private val metaFlow = combine(
        repo.homeStats,
        repo.weeklyReports,
        repo.isScanning,
        prefs.preferencesFlow,
    ) { stats, reports, scanning, userPrefs ->
        MetaBundle(stats, reports, scanning, userPrefs)
    }

    private val filterFlow = combine(
        _hasAudioPermission,
        _songSearchQuery,
        _albumSearchQuery,
        _statusMessage,
    ) { hasPerm, songQuery, albumQuery, msg ->
        FilterBundle(hasPerm, songQuery, albumQuery, msg)
    }

    private var lastSongsRef: List<Song>? = null
    private var lastSongSort: SongSortOrder? = null
    private var cachedSortedSongs: List<Song> = emptyList()
    private var lastAlbumsRef: List<Album>? = null
    private var lastAlbumSort: AlbumSortOrder? = null
    private var cachedSortedAlbums: List<Album> = emptyList()

    val libraryState: StateFlow<LibraryUiState> = combine(
        baseLibraryFlow,
        metaFlow,
        filterFlow,
    ) { lib, meta, filter ->
        val sOrder = meta.userPrefs.songSortOrder
        if (lib.songs !== lastSongsRef || sOrder != lastSongSort) {
            cachedSortedSongs = sortSongs(lib.songs, sOrder)
            lastSongsRef = lib.songs
            lastSongSort = sOrder
        }
        val aOrder = meta.userPrefs.albumSortOrder
        if (lib.albums !== lastAlbumsRef || aOrder != lastAlbumSort) {
            cachedSortedAlbums = sortAlbums(lib.albums, aOrder)
            lastAlbumsRef = lib.albums
            lastAlbumSort = aOrder
        }
        LibraryUiState(
            allSongs = cachedSortedSongs,
            allAlbums = cachedSortedAlbums,
            allArtists = lib.artists,
            playlists = lib.playlists,
            favoriteSongIds = lib.favorites,
            homeStats = meta.stats,
            weeklyReports = meta.reports,
            isScanning = meta.isScanning,
            themeMode = meta.userPrefs.themeMode,
            designStyle = meta.userPrefs.designStyle,
            decorativeAnimations = meta.userPrefs.decorativeAnimations,
            dynamicColor = meta.userPrefs.dynamicColor,
            songSortOrder = sOrder,
            albumSortOrder = aOrder,
            hasAudioPermission = filter.hasPerm,
            songSearchQuery = filter.songQuery,
            albumSearchQuery = filter.albumQuery,
            statusMessage = filter.msg,
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = LibraryUiState(),
        )

    init {
        viewModelScope.launch {
            repo.ensureDefaultPlaylists()
        }
        connectMediaController()
        // Restore artwork palette defaults
        refreshArtworkPalette(null)
    }

    private fun connectMediaController() {
        val token = SessionToken(app, ComponentName(app, HarmonyPlaybackService::class.java))
        val future = MediaController.Builder(app, token).buildAsync()
        controllerFuture = future
        future.addListener(
            {
                try {
                    val controller = future.get()
                    mediaController = controller
                    controller.addListener(controllerListener)
                    syncFromController(controller)
                    if (controller.isPlaying) startProgressPolling()
                } catch (_: Exception) {
                    // Service connection failed gracefully; user can retry via playback.
                }
            },
            ContextCompat.getMainExecutor(app),
        )
    }

    private val controllerListener = object : Player.Listener {
        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            if (_playbackState.value.sleepTimerEndOfTrack && reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO) {
                mediaController?.pause()
                clearSleepTimer()
                _statusMessage.value = "Sleep timer paused playback"
            }
            mediaController?.let { syncFromController(it) }
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            mediaController?.let { syncFromController(it) }
            if (isPlaying) startProgressPolling() else stopProgressPolling()
        }

        override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
            _playbackState.update { it.copy(shuffleEnabled = shuffleModeEnabled) }
        }

        override fun onRepeatModeChanged(repeatMode: Int) {
            _playbackState.update { it.copy(repeatMode = repeatMode.toRepeatState()) }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            mediaController?.let { syncFromController(it) }
        }
    }

    private fun syncFromController(controller: MediaController) {
        val item = controller.currentMediaItem
        val song = item?.mediaId?.let { songMapCache[it] } ?: _playbackState.value.currentSong?.takeIf {
            it.id == item?.mediaId
        }
        val duration = controller.duration.takeIf { it > 0L } ?: song?.durationMs ?: 0L
        val pos = controller.currentPosition.coerceIn(0L, duration.coerceAtLeast(1L))
        val queueIds = (0 until controller.mediaItemCount).mapNotNull { idx ->
            songMapCache[controller.getMediaItemAt(idx).mediaId]
        }

        _positionMs.value = pos
        _playbackState.update { prev ->
            prev.copy(
                currentSong = song,
                queue = if (queueIds.isNotEmpty()) queueIds else prev.queue,
                currentIndex = controller.currentMediaItemIndex.coerceAtLeast(0),
                isPlaying = controller.isPlaying,
                durationMs = duration,
                shuffleEnabled = controller.shuffleModeEnabled,
                repeatMode = controller.repeatMode.toRepeatState(),
            )
        }
        refreshArtworkPalette(song?.artworkUri)
    }

    private fun refreshArtworkPalette(artworkUri: String?) {
        if (artworkUri == lastLoadedArtworkUri) return
        lastLoadedArtworkUri = artworkUri
        paletteJob?.cancel()
        paletteJob = viewModelScope.launch {
            val processed = ArtworkPaletteExtractor.process(app, artworkUri)
            _playbackState.update {
                it.copy(
                    artworkColors = processed.colors,
                    blurredArtwork = processed.blurredBackground,
                )
            }
        }
    }

    private fun startProgressPolling() {
        if (progressJob?.isActive == true) return
        progressJob = viewModelScope.launch {
            while (isActive) {
                val controller = mediaController
                if (controller != null && controller.isPlaying) {
                    val dur = controller.duration.takeIf { it > 0L } ?: _playbackState.value.durationMs
                    val pos = controller.currentPosition.coerceAtLeast(0L)
                    _positionMs.value = pos
                    if (dur != _playbackState.value.durationMs) {
                        _playbackState.update { it.copy(durationMs = dur) }
                    }
                }
                delay(200L)
            }
        }
    }

    private fun stopProgressPolling() {
        progressJob?.cancel()
        progressJob = null
    }

    fun onPermissionResult(granted: Boolean) {
        _hasAudioPermission.value = granted
        if (granted) {
            rescanLibrary()
        }
    }

    fun rescanLibrary() {
        viewModelScope.launch {
            repo.scanLibrary()
        }
    }

    fun importAudioFiles(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            val count = repo.importAudioUris(uris)
            _statusMessage.value = if (count > 0) {
                "Imported $count audio ${if (count == 1) "file" else "files"}"
            } else {
                "Couldn't read selected audio files"
            }
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun playSong(song: Song, queue: List<Song> = listOf(song), shuffle: Boolean = false) {
        val controller = mediaController ?: return
        val orderedQueue = if (queue.isEmpty()) listOf(song) else queue
        val startIndex = orderedQueue.indexOfFirst { it.id == song.id }.coerceAtLeast(0)

        val mediaItems = orderedQueue.map { it.toMediaItem() }
        controller.shuffleModeEnabled = shuffle
        controller.setMediaItems(mediaItems, startIndex, 0L)
        controller.prepare()
        controller.play()

        _positionMs.value = 0L
        _playbackState.update {
            it.copy(
                currentSong = song,
                queue = orderedQueue,
                currentIndex = startIndex,
                isPlaying = true,
                durationMs = song.durationMs,
                shuffleEnabled = shuffle,
            )
        }
        refreshArtworkPalette(song.artworkUri)
        startProgressPolling()
    }

    fun playAlbum(album: Album, shuffle: Boolean = false) {
        if (album.songs.isEmpty()) return
        val startSong = if (shuffle) album.songs.random() else album.songs.first()
        playSong(startSong, album.songs, shuffle)
    }

    fun playAll(songs: List<Song>, shuffle: Boolean = false) {
        if (songs.isEmpty()) return
        val startSong = if (shuffle) songs.random() else songs.first()
        playSong(startSong, songs, shuffle)
    }

    fun playFromQueue(index: Int) {
        val controller = mediaController ?: return
        if (index in 0 until controller.mediaItemCount) {
            controller.seekToDefaultPosition(index)
            controller.play()
        }
    }

    fun togglePlayPause() {
        val now = android.os.SystemClock.elapsedRealtime()
        if (now - lastPlayToggleMs < 100L) return
        lastPlayToggleMs = now
        val controller = mediaController ?: return
        if (controller.isPlaying) {
            controller.pause()
        } else {
            if (controller.mediaItemCount == 0 && libraryState.value.allSongs.isNotEmpty()) {
                playAll(libraryState.value.allSongs)
            } else {
                controller.play()
            }
        }
    }

    fun skipNext() {
        val now = android.os.SystemClock.elapsedRealtime()
        if (now - lastSkipActionMs < 160L) return
        lastSkipActionMs = now
        val controller = mediaController ?: return
        if (controller.hasNextMediaItem()) {
            controller.seekToNextMediaItem()
        } else if (controller.mediaItemCount > 0) {
            controller.seekToDefaultPosition(0)
        }
    }

    fun skipPrevious() {
        val now = android.os.SystemClock.elapsedRealtime()
        if (now - lastSkipActionMs < 160L) return
        lastSkipActionMs = now
        val controller = mediaController ?: return
        if (controller.currentPosition > 3_500L) {
            controller.seekTo(0L)
        } else if (controller.hasPreviousMediaItem()) {
            controller.seekToPreviousMediaItem()
        } else if (controller.mediaItemCount > 0) {
            controller.seekToDefaultPosition(controller.mediaItemCount - 1)
        }
    }

    fun seekTo(positionMs: Long) {
        val controller = mediaController ?: return
        val clamped = positionMs.coerceIn(0L, _playbackState.value.durationMs.coerceAtLeast(1L))
        controller.seekTo(clamped)
        _positionMs.value = clamped
    }

    fun toggleShuffle() {
        val next = !_playbackState.value.shuffleEnabled
        mediaController?.shuffleModeEnabled = next
        _playbackState.update { it.copy(shuffleEnabled = next) }
        viewModelScope.launch { prefs.setShuffle(next) }
    }

    fun cycleRepeat() {
        val next = when (_playbackState.value.repeatMode) {
            RepeatModeState.OFF -> RepeatModeState.ALL
            RepeatModeState.ALL -> RepeatModeState.ONE
            RepeatModeState.ONE -> RepeatModeState.OFF
        }
        mediaController?.repeatMode = next.toPlayerRepeatMode()
        _playbackState.update { it.copy(repeatMode = next) }
        viewModelScope.launch { prefs.setRepeatMode(next) }
    }

    fun toggleFavorite(songId: String) {
        viewModelScope.launch {
            repo.toggleFavorite(songId)
        }
    }

    fun createPlaylist(name: String, description: String = "") {
        if (name.isBlank()) return
        viewModelScope.launch {
            repo.createPlaylist(name, description)
            _statusMessage.value = "Created playlist \"$name\""
        }
    }

    fun deletePlaylist(playlistId: Long) {
        viewModelScope.launch {
            repo.deletePlaylist(playlistId)
            _statusMessage.value = "Playlist removed"
        }
    }

    fun addSongToPlaylist(playlistId: Long, songId: String, playlistName: String) {
        viewModelScope.launch {
            repo.addSongToPlaylist(playlistId, songId)
            _statusMessage.value = "Added to $playlistName"
        }
    }

    fun removeSongFromPlaylist(playlistId: Long, songId: String) {
        viewModelScope.launch {
            repo.removeSongFromPlaylist(playlistId, songId)
        }
    }

    fun setSleepTimer(option: SleepTimerOption) {
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        when (option.minutes) {
            null -> {
                _playbackState.update {
                    it.copy(sleepTimerRemainingSec = null, sleepTimerEndOfTrack = false)
                }
                _statusMessage.value = "Sleep timer turned off"
            }
            -1 -> {
                _playbackState.update {
                    it.copy(sleepTimerRemainingSec = null, sleepTimerEndOfTrack = true)
                }
                _statusMessage.value = "Sleep timer: end of current track"
            }
            else -> {
                val totalSeconds = option.minutes * 60
                _playbackState.update {
                    it.copy(sleepTimerRemainingSec = totalSeconds, sleepTimerEndOfTrack = false)
                }
                _statusMessage.value = "Sleep timer set for ${option.label}"
                sleepTimerJob = viewModelScope.launch {
                    var remaining = totalSeconds
                    while (remaining > 0 && isActive) {
                        delay(1_000L)
                        remaining--
                        _playbackState.update { it.copy(sleepTimerRemainingSec = remaining) }
                    }
                    if (remaining <= 0) {
                        mediaController?.pause()
                        clearSleepTimer()
                        _statusMessage.value = "Sleep timer paused playback"
                    }
                }
            }
        }
    }

    private fun clearSleepTimer() {
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        _playbackState.update {
            it.copy(sleepTimerRemainingSec = null, sleepTimerEndOfTrack = false)
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { prefs.setThemeMode(mode) }
    }

    fun setDesignStyle(style: AppDesignStyle) {
        viewModelScope.launch { prefs.setDesignStyle(style) }
    }

    fun setDecorativeAnimations(enabled: Boolean) {
        viewModelScope.launch { prefs.setDecorativeAnimations(enabled) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { prefs.setDynamicColor(enabled) }
    }

    fun setSongSortOrder(order: SongSortOrder) {
        viewModelScope.launch { prefs.setSongSortOrder(order) }
    }

    fun setAlbumSortOrder(order: AlbumSortOrder) {
        viewModelScope.launch { prefs.setAlbumSortOrder(order) }
    }

    fun updateSongSearch(query: String) {
        _songSearchQuery.value = query
    }

    fun updateAlbumSearch(query: String) {
        _albumSearchQuery.value = query
    }

    private fun sortSongs(songs: List<Song>, order: SongSortOrder): List<Song> = when (order) {
        SongSortOrder.TITLE -> songs.sortedBy { it.title.lowercase() }
        SongSortOrder.ARTIST -> songs.sortedWith(compareBy({ it.artist.lowercase() }, { it.title.lowercase() }))
        SongSortOrder.ALBUM -> songs.sortedWith(compareBy({ it.album.lowercase() }, { it.trackNumber }, { it.title.lowercase() }))
        SongSortOrder.DATE_ADDED -> songs.sortedByDescending { it.dateAddedSec }
        SongSortOrder.DURATION -> songs.sortedByDescending { it.durationMs }
    }

    private fun sortAlbums(albums: List<Album>, order: AlbumSortOrder): List<Album> = when (order) {
        AlbumSortOrder.NAME -> albums.sortedBy { it.name.lowercase() }
        AlbumSortOrder.ARTIST -> albums.sortedWith(compareBy({ it.artist.lowercase() }, { it.name.lowercase() }))
        AlbumSortOrder.SONG_COUNT -> albums.sortedByDescending { it.songCount }
        AlbumSortOrder.YEAR -> albums.sortedByDescending { it.year }
    }

    private fun Song.toMediaItem(): MediaItem {
        val meta = MediaMetadata.Builder()
            .setTitle(title)
            .setArtist(artist)
            .setAlbumTitle(album)
            .setArtworkUri(artworkUri?.let { Uri.parse(it) })
            .build()
        return MediaItem.Builder()
            .setMediaId(id)
            .setUri(Uri.parse(contentUri))
            .setMediaMetadata(meta)
            .build()
    }

    private fun Int.toRepeatState(): RepeatModeState = when (this) {
        Player.REPEAT_MODE_ALL -> RepeatModeState.ALL
        Player.REPEAT_MODE_ONE -> RepeatModeState.ONE
        else -> RepeatModeState.OFF
    }

    private fun RepeatModeState.toPlayerRepeatMode(): Int = when (this) {
        RepeatModeState.ALL -> Player.REPEAT_MODE_ALL
        RepeatModeState.ONE -> Player.REPEAT_MODE_ONE
        RepeatModeState.OFF -> Player.REPEAT_MODE_OFF
    }

    override fun onCleared() {
        stopProgressPolling()
        sleepTimerJob?.cancel()
        mediaController?.removeListener(controllerListener)
        controllerFuture?.let { MediaController.releaseFuture(it) }
        super.onCleared()
    }

    private data class BaseLibraryBundle(
        val songs: List<Song>,
        val albums: List<Album>,
        val artists: List<Artist>,
        val playlists: List<Playlist>,
        val favorites: Set<String>,
    )

    private data class MetaBundle(
        val stats: HomeStats,
        val reports: List<WeeklyReportEntity>,
        val isScanning: Boolean,
        val userPrefs: com.example.data.UserPreferences,
    )

    private data class FilterBundle(
        val hasPerm: Boolean,
        val songQuery: String,
        val albumQuery: String,
        val msg: String?,
    )
}
