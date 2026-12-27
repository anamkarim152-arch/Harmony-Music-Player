package com.example.playback

import android.app.PendingIntent
import android.content.Intent
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.example.HarmonyApplication
import com.example.MainActivity
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

@OptIn(UnstableApi::class)
class HarmonyPlaybackService : MediaSessionService() {

    private var mediaSession: MediaSession? = null
    private var exoPlayer: ExoPlayer? = null
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // Listening telemetry accumulator for automatic local statistics even when screen is off
    private var activeSongId: String? = null
    private var activeStartEpochMs: Long = 0L
    private var accumulatedMs: Long = 0L
    private var recordedForCurrentPlay: Boolean = false

    override fun onCreate() {
        super.onCreate()

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        val player = ExoPlayer.Builder(this)
            .setAudioAttributes(audioAttributes, true) // Automatic audio focus handling
            .setHandleAudioBecomingNoisy(true) // Pause cleanly when headset disconnects
            .setWakeMode(C.WAKE_MODE_LOCAL) // Reliable screen-off offline playback
            .build()

        player.addListener(playbackTrackerListener)
        exoPlayer = player

        val notificationProvider = DefaultMediaNotificationProvider.Builder(this)
            .setChannelId(CHANNEL_ID)
            .setChannelName(R.string.channel_playback_name)
            .setNotificationId(NOTIFICATION_ID)
            .build()
        setMediaNotificationProvider(notificationProvider)

        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_NOW_PLAYING, true)
        }
        val sessionActivityPendingIntent = PendingIntent.getActivity(
            this,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        mediaSession = MediaSession.Builder(this, player)
            .setSessionActivity(sessionActivityPendingIntent)
            .build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        return mediaSession
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = exoPlayer
        if (player == null || !player.playWhenReady || player.mediaItemCount == 0) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        flushActiveListening()
        exoPlayer?.removeListener(playbackTrackerListener)
        mediaSession?.release()
        mediaSession = null
        exoPlayer?.release()
        exoPlayer = null
        serviceScope.cancel()
        super.onDestroy()
    }

    private val playbackTrackerListener = object : Player.Listener {
        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            flushActiveListening()
            activeSongId = mediaItem?.mediaId?.takeIf { it.isNotBlank() }
            recordedForCurrentPlay = false
            accumulatedMs = 0L
            activeStartEpochMs = if (exoPlayer?.isPlaying == true) System.currentTimeMillis() else 0L
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            val now = System.currentTimeMillis()
            if (isPlaying) {
                if (activeSongId == null) {
                    activeSongId = exoPlayer?.currentMediaItem?.mediaId?.takeIf { it.isNotBlank() }
                }
                activeStartEpochMs = now
            } else {
                if (activeStartEpochMs > 0L) {
                    accumulatedMs += (now - activeStartEpochMs).coerceAtLeast(0L)
                    activeStartEpochMs = 0L
                }
                persistCurrentPosition()
                if (accumulatedMs >= MIN_RECORD_MS && !recordedForCurrentPlay) {
                    recordEvent(activeSongId, accumulatedMs)
                    recordedForCurrentPlay = true
                }
            }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            if (playbackState == Player.STATE_ENDED) {
                flushActiveListening()
            }
        }
    }

    private fun flushActiveListening() {
        val now = System.currentTimeMillis()
        if (activeStartEpochMs > 0L) {
            accumulatedMs += (now - activeStartEpochMs).coerceAtLeast(0L)
            activeStartEpochMs = 0L
        }
        val songId = activeSongId
        val duration = exoPlayer?.duration?.takeIf { it > 0L } ?: 0L
        val threshold = if (duration in 1L..30_000L) (duration / 2L).coerceAtLeast(3_000L) else MIN_RECORD_MS

        if (songId != null && !recordedForCurrentPlay && accumulatedMs >= threshold) {
            recordEvent(songId, accumulatedMs)
            recordedForCurrentPlay = true
        }
        accumulatedMs = 0L
        persistCurrentPosition()
    }

    private fun recordEvent(songId: String?, listenedMs: Long) {
        if (songId.isNullOrBlank()) return
        val app = application as? HarmonyApplication ?: return
        serviceScope.launch {
            app.container.musicRepository.recordPlayEvent(songId, listenedMs)
        }
    }

    private fun persistCurrentPosition() {
        val app = application as? HarmonyApplication ?: return
        val songId = exoPlayer?.currentMediaItem?.mediaId?.takeIf { it.isNotBlank() }
        val pos = exoPlayer?.currentPosition ?: 0L
        serviceScope.launch {
            app.container.preferencesRepository.saveLastPlayback(songId, pos)
        }
    }

    companion object {
        const val CHANNEL_ID = "harmony_playback_channel"
        const val NOTIFICATION_ID = 1001
        const val EXTRA_OPEN_NOW_PLAYING = "extra_open_now_playing"
        private const val MIN_RECORD_MS = 10_000L
    }
}
