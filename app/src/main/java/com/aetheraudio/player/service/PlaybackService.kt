package com.aetheraudio.player.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Binder
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.aetheraudio.player.MainActivity
import com.aetheraudio.player.R
import com.aetheraudio.player.audio.AudioEngineController
import com.aetheraudio.player.model.PlaybackState
import com.aetheraudio.player.model.Track
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@UnstableApi
class PlaybackService : MediaSessionService() {

    private var mediaSession: MediaSession? = null
    private lateinit var exoPlayer: ExoPlayer
    lateinit var audioEngineController: AudioEngineController
        private set

    private val serviceScope = CoroutineScope(Dispatchers.Main + Job())
    private var progressJob: Job? = null
    private var sleepTimerJob: Job? = null

    private val _playbackState = MutableStateFlow(PlaybackState())
    val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    private val currentQueue = mutableListOf<Track>()
    private var currentTrackIndex = 0

    private val localBinder = LocalBinder()

    inner class LocalBinder : Binder() {
        fun getService(): PlaybackService = this@PlaybackService
    }

    override fun onCreate() {
        super.onCreate()

        audioEngineController = AudioEngineController(this)

        // Configure DefaultAudioSink with Float PCM output enabled
        val renderersFactory = object : DefaultRenderersFactory(this) {
            override fun buildAudioSink(
                context: Context,
                enableFloatOutput: Boolean,
                enableAudioTrackPlaybackParams: Boolean
            ): AudioSink {
                return DefaultAudioSink.Builder(context)
                    .setEnableFloatOutput(true) // 32-bit float audio pipeline
                    .build()
            }
        }

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        exoPlayer = ExoPlayer.Builder(this, renderersFactory)
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .build()

        exoPlayer.addListener(playerListener)

        val sessionActivityIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            sessionActivityIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        mediaSession = MediaSession.Builder(this, exoPlayer)
            .setSessionActivity(pendingIntent)
            .build()

        serviceScope.launch {
            audioEngineController.isBitPerfectActive.collect { bitPerfect ->
                _playbackState.value = _playbackState.value.copy(isBitPerfectActive = bitPerfect)
            }
        }

        createNotificationChannel()
    }

    private val playerListener = object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            when (playbackState) {
                Player.STATE_READY -> {
                    audioEngineController.attachAudioSession(exoPlayer.audioSessionId)
                    startProgressTracker()
                    updateState()
                }
                Player.STATE_ENDED -> {
                    handleTrackEnded()
                }
                else -> {
                    updateState()
                }
            }
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            updateState()
            if (isPlaying) {
                startProgressTracker()
            } else {
                stopProgressTracker()
            }
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            val windowIndex = exoPlayer.currentMediaItemIndex
            if (windowIndex in currentQueue.indices) {
                currentTrackIndex = windowIndex
            }
            updateState()
        }
    }

    private fun startProgressTracker() {
        progressJob?.cancel()
        progressJob = serviceScope.launch {
            while (isActive) {
                val currentPos = exoPlayer.currentPosition.coerceAtLeast(0L)
                val duration = exoPlayer.duration.coerceAtLeast(0L)
                _playbackState.value = _playbackState.value.copy(
                    currentPositionMs = currentPos,
                    durationMs = if (duration > 0) duration else _playbackState.value.durationMs
                )
                delay(300)
            }
        }
    }

    private fun stopProgressTracker() {
        progressJob?.cancel()
    }

    private fun handleTrackEnded() {
        if (_playbackState.value.repeatMode == Player.REPEAT_MODE_ONE) {
            exoPlayer.seekTo(0)
            exoPlayer.play()
        } else if (currentTrackIndex < currentQueue.size - 1) {
            skipToNext()
        } else if (_playbackState.value.repeatMode == Player.REPEAT_MODE_ALL) {
            playTrackAtIndex(0)
        } else {
            _playbackState.value = _playbackState.value.copy(isPlaying = false)
        }
    }

    private fun updateState() {
        val currentTrack = currentQueue.getOrNull(currentTrackIndex)
        _playbackState.value = _playbackState.value.copy(
            currentTrack = currentTrack,
            isPlaying = exoPlayer.isPlaying,
            currentPositionMs = exoPlayer.currentPosition.coerceAtLeast(0L),
            durationMs = if (exoPlayer.duration > 0) exoPlayer.duration else (currentTrack?.durationMs ?: 0L),
            isShuffle = exoPlayer.shuffleModeEnabled,
            repeatMode = exoPlayer.repeatMode,
            playbackSpeed = exoPlayer.playbackParameters.speed,
            queue = currentQueue.toList(),
            queueIndex = currentTrackIndex
        )
    }

    fun playQueue(tracks: List<Track>, startIndex: Int = 0) {
        if (tracks.isEmpty()) return
        currentQueue.clear()
        currentQueue.addAll(tracks)
        currentTrackIndex = startIndex.coerceIn(0, currentQueue.size - 1)

        val mediaItems = tracks.map { track ->
            MediaItem.Builder()
                .setMediaId(track.id.toString())
                .setUri(Uri.parse(track.path))
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(track.title)
                        .setArtist(track.artist)
                        .setAlbumTitle(track.album)
                        .build()
                )
                .build()
        }

        exoPlayer.setMediaItems(mediaItems, currentTrackIndex, 0L)
        exoPlayer.prepare()
        exoPlayer.play()
        updateState()
    }

    fun playTrackAtIndex(index: Int) {
        if (index in currentQueue.indices) {
            currentTrackIndex = index
            exoPlayer.seekToDefaultPosition(index)
            exoPlayer.play()
            updateState()
        }
    }

    fun togglePlayPause() {
        if (exoPlayer.isPlaying) {
            exoPlayer.pause()
        } else {
            if (exoPlayer.playbackState == Player.STATE_IDLE && currentQueue.isNotEmpty()) {
                playTrackAtIndex(currentTrackIndex)
            } else {
                exoPlayer.play()
            }
        }
        updateState()
    }

    fun seekTo(positionMs: Long) {
        exoPlayer.seekTo(positionMs)
        _playbackState.value = _playbackState.value.copy(currentPositionMs = positionMs)
    }

    fun skipBack10() {
        val newPos = (exoPlayer.currentPosition - 10000L).coerceAtLeast(0L)
        seekTo(newPos)
    }

    fun skipForward10() {
        val dur = if (exoPlayer.duration > 0) exoPlayer.duration else (_playbackState.value.currentTrack?.durationMs ?: 0L)
        val newPos = (exoPlayer.currentPosition + 10000L).coerceAtMost(dur)
        seekTo(newPos)
    }

    fun skipToNext() {
        if (currentTrackIndex < currentQueue.size - 1) {
            playTrackAtIndex(currentTrackIndex + 1)
        } else if (_playbackState.value.repeatMode == Player.REPEAT_MODE_ALL && currentQueue.isNotEmpty()) {
            playTrackAtIndex(0)
        }
    }

    fun skipToPrevious() {
        if (exoPlayer.currentPosition > 3000L) {
            seekTo(0L)
        } else if (currentTrackIndex > 0) {
            playTrackAtIndex(currentTrackIndex - 1)
        } else {
            seekTo(0L)
        }
    }

    fun toggleShuffle() {
        val newShuffle = !exoPlayer.shuffleModeEnabled
        exoPlayer.shuffleModeEnabled = newShuffle
        _playbackState.value = _playbackState.value.copy(isShuffle = newShuffle)
    }

    fun cycleRepeatMode() {
        val newMode = when (exoPlayer.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
        exoPlayer.repeatMode = newMode
        _playbackState.value = _playbackState.value.copy(repeatMode = newMode)
    }

    fun setPlaybackSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.5f, 2.0f)
        exoPlayer.setPlaybackSpeed(clamped)
        _playbackState.value = _playbackState.value.copy(playbackSpeed = clamped)
    }

    fun setSleepTimer(minutes: Int) {
        sleepTimerJob?.cancel()
        if (minutes <= 0) {
            _playbackState.value = _playbackState.value.copy(sleepTimerRemainingSeconds = 0)
            return
        }

        var remaining = minutes * 60
        _playbackState.value = _playbackState.value.copy(sleepTimerRemainingSeconds = remaining)

        sleepTimerJob = serviceScope.launch {
            while (remaining > 0) {
                delay(1000)
                remaining--
                _playbackState.value = _playbackState.value.copy(sleepTimerRemainingSeconds = remaining)
            }
            exoPlayer.pause()
            _playbackState.value = _playbackState.value.copy(sleepTimerRemainingSeconds = 0)
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "aether_playback_channel",
                "Aether Audio Playback",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Offline audiophile media controls"
                setShowBadge(false)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        return mediaSession
    }

    override fun onBind(intent: Intent?): IBinder {
        super.onBind(intent)
        return localBinder
    }

    override fun onDestroy() {
        progressJob?.cancel()
        sleepTimerJob?.cancel()
        audioEngineController.release()
        exoPlayer.removeListener(playerListener)
        mediaSession?.run {
            player.release()
            release()
            mediaSession = null
        }
        super.onDestroy()
    }
}
