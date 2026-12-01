package com.aetheraudio.player.ui.viewmodel

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aetheraudio.player.AetherApp
import com.aetheraudio.player.data.local.ExcludedFolderEntity
import com.aetheraudio.player.data.scanner.LrcParser
import com.aetheraudio.player.model.Album
import com.aetheraudio.player.model.AppFontFamily
import com.aetheraudio.player.model.EqSettings
import com.aetheraudio.player.model.FolderItem
import com.aetheraudio.player.model.LyricsLine
import com.aetheraudio.player.model.NowPlayingLayout
import com.aetheraudio.player.model.PlaybackState
import com.aetheraudio.player.model.ResamplingRate
import com.aetheraudio.player.model.ThemeSettings
import com.aetheraudio.player.model.Track
import com.aetheraudio.player.model.VisualMode
import com.aetheraudio.player.service.PlaybackService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

class PlayerViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as AetherApp
    private val db = app.database
    private val trackDao = db.trackDao()
    private val prefsRepo = app.preferencesRepository
    private val audioScanner = app.audioScanner

    private var playbackService: PlaybackService? = null
    private val _isServiceBound = MutableStateFlow(false)

    private val _playbackState = MutableStateFlow(PlaybackState())
    val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    val allTracks: StateFlow<List<Track>> = trackDao.getAllTracksFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalTrackCount: StateFlow<Int> = trackDao.getTrackCountFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalSizeBytes: StateFlow<Long> = trackDao.getTotalSizeBytesFlow()
        .combine(MutableStateFlow(0L)) { size, _ -> size ?: 0L }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val themeSettings: StateFlow<ThemeSettings> = prefsRepo.themeSettingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThemeSettings())

    val eqSettings: StateFlow<EqSettings> = prefsRepo.eqSettingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), EqSettings())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedFilterChip = MutableStateFlow("Folders")
    val selectedFilterChip: StateFlow<String> = _selectedFilterChip.asStateFlow()

    private val _currentLyrics = MutableStateFlow<List<LyricsLine>>(emptyList())
    val currentLyrics: StateFlow<List<LyricsLine>> = _currentLyrics.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    // Derived Albums
    val allAlbums: StateFlow<List<Album>> = allTracks.combine(MutableStateFlow(Unit)) { tracks, _ ->
        tracks.groupBy { it.albumId }.map { (albumId, albumTracks) ->
            val first = albumTracks.first()
            Album(
                id = albumId,
                title = first.album,
                artist = first.artist,
                trackCount = albumTracks.size,
                formatBadge = first.formatBadge,
                artworkUri = null
            )
        }.sortedBy { it.title }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Derived Recent Folders
    val recentFolders: StateFlow<List<FolderItem>> = allTracks.combine(MutableStateFlow(Unit)) { tracks, _ ->
        tracks.groupBy { it.folderPath }.map { (folderPath, folderTracks) ->
            val folderName = if (folderPath.isNotBlank()) File(folderPath).name else "Music"
            FolderItem(
                folderPath = folderPath,
                folderName = folderName,
                trackCount = folderTracks.size,
                artworkUri = null
            )
        }.filter { it.folderPath.isNotBlank() }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Search Results
    val searchResults: StateFlow<List<Track>> = allTracks.combine(_searchQuery) { tracks, query ->
        if (query.isBlank()) {
            emptyList()
        } else {
            tracks.filter {
                it.title.contains(query, ignoreCase = true) ||
                it.artist.contains(query, ignoreCase = true) ||
                it.album.contains(query, ignoreCase = true) ||
                it.path.contains(query, ignoreCase = true)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            if (service is PlaybackService.LocalBinder) {
                playbackService = service.getService()
                _isServiceBound.value = true

                viewModelScope.launch {
                    playbackService?.playbackState?.collect { state ->
                        _playbackState.value = state
                        loadLyricsForTrack(state.currentTrack)
                    }
                }

                // If no track is playing yet, preload the first track
                if (_playbackState.value.currentTrack == null && allTracks.value.isNotEmpty()) {
                    val tracks = allTracks.value
                    playbackService?.playQueue(tracks, 0)
                    playbackService?.togglePlayPause() // start in paused state
                }
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            playbackService = null
            _isServiceBound.value = false
        }
    }

    init {
        bindPlaybackService()
        scanAudioFiles()
    }

    fun bindPlaybackService() {
        val intent = Intent(app, PlaybackService::class.java)
        app.startService(intent)
        app.bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
    }

    fun scanAudioFiles() {
        viewModelScope.launch {
            _isScanning.value = true
            audioScanner.scanLocalAudio()
            _isScanning.value = false

            // Pre-load default track if queue is empty
            if (_playbackState.value.currentTrack == null) {
                val list = trackDao.getAllTracks()
                if (list.isNotEmpty()) {
                    _playbackState.value = _playbackState.value.copy(
                        currentTrack = list.first(),
                        queue = list,
                        queueIndex = 0,
                        durationMs = list.first().durationMs
                    )
                }
            }
        }
    }

    fun playTrack(track: Track, newQueue: List<Track> = allTracks.value) {
        val targetQueue = if (newQueue.isNotEmpty()) newQueue else listOf(track)
        val index = targetQueue.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
        playbackService?.playQueue(targetQueue, index)
    }

    fun togglePlayPause() {
        playbackService?.togglePlayPause()
    }

    fun seekTo(positionMs: Long) {
        playbackService?.seekTo(positionMs)
    }

    fun skipBack10() {
        playbackService?.skipBack10()
    }

    fun skipForward10() {
        playbackService?.skipForward10()
    }

    fun skipNext() {
        playbackService?.skipToNext()
    }

    fun skipPrevious() {
        playbackService?.skipToPrevious()
    }

    fun toggleShuffle() {
        playbackService?.toggleShuffle()
    }

    fun cycleRepeatMode() {
        playbackService?.cycleRepeatMode()
    }

    fun setSleepTimer(minutes: Int) {
        playbackService?.setSleepTimer(minutes)
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setFilterChip(chip: String) {
        _selectedFilterChip.value = chip
    }

    // EQ & DSP
    fun setEqPreset(presetName: String) {
        val levels = when (presetName) {
            "Audiophile Flat" -> List(10) { 0f }
            "Warm Acoustic" -> listOf(0.5f, 1.2f, 2.5f, 1.8f, 0.4f, -0.6f, 0.8f, 2.2f, 3.4f, 1.5f)
            "Studio Reference" -> listOf(1.0f, 1.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.5f, 1.0f, 1.2f, 1.5f)
            "Bass Precision" -> listOf(6.0f, 5.0f, 3.5f, 1.5f, 0.0f, 0.0f, 0.0f, 0.5f, 1.0f, 1.2f)
            else -> eqSettings.value.bandLevels
        }
        val newSettings = eqSettings.value.copy(
            activePreset = presetName,
            bandLevels = levels
        )
        updateEqSettingsInternal(newSettings)
    }

    fun setEqBandLevel(bandIndex: Int, levelDb: Float) {
        if (bandIndex !in 0..9) return
        val current = eqSettings.value.bandLevels.toMutableList()
        current[bandIndex] = levelDb.coerceIn(-12f, 12f)
        val newSettings = eqSettings.value.copy(
            activePreset = "Custom",
            bandLevels = current
        )
        updateEqSettingsInternal(newSettings)
    }

    fun toggleEqBypass(bypassed: Boolean) {
        val newSettings = eqSettings.value.copy(isBypassed = bypassed)
        updateEqSettingsInternal(newSettings)
    }

    private fun updateEqSettingsInternal(settings: EqSettings) {
        viewModelScope.launch {
            prefsRepo.updateEqSettings(settings)
            playbackService?.audioEngineController?.applyEqSettings(settings)
        }
    }

    // Theme & Audio Pipeline
    fun setVisualMode(mode: VisualMode) {
        viewModelScope.launch { prefsRepo.updateVisualMode(mode) }
    }

    fun setNowPlayingLayout(layout: NowPlayingLayout) {
        viewModelScope.launch { prefsRepo.updateLayoutStyle(layout) }
    }

    fun setFontFamily(font: AppFontFamily) {
        viewModelScope.launch { prefsRepo.updateFontFamily(font) }
    }

    fun setBitPerfectOutput(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.updateBitPerfectOutput(enabled)
            playbackService?.audioEngineController?.setBitPerfectPreference(enabled)
        }
    }

    fun setResamplingRate(rate: ResamplingRate) {
        viewModelScope.launch { prefsRepo.updateResamplingRate(rate) }
    }

    fun setReplayGain(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.updateReplayGain(enabled) }
    }

    fun setGaplessPlayback(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.updateGaplessPlayback(enabled) }
    }

    fun resetAudioEngineDefaults() {
        viewModelScope.launch {
            prefsRepo.resetAudioEngineDefaults()
            val flat = EqSettings(isBypassed = false, activePreset = "Audiophile Flat", bandLevels = List(10) { 0f })
            playbackService?.audioEngineController?.applyEqSettings(flat)
            playbackService?.audioEngineController?.setBitPerfectPreference(true)
        }
    }

    fun excludeFolder(path: String) {
        viewModelScope.launch {
            trackDao.excludeFolder(ExcludedFolderEntity(path))
        }
    }

    private fun loadLyricsForTrack(track: Track?) {
        if (track == null) {
            _currentLyrics.value = emptyList()
            return
        }

        if (track.lyricsPath != null) {
            val file = File(track.lyricsPath)
            val parsed = LrcParser.parse(file)
            if (parsed.isNotEmpty()) {
                _currentLyrics.value = parsed
                return
            }
        }

        // Demo audiophile synced lyrics for fallback
        _currentLyrics.value = listOf(
            LyricsLine(0L, "Deep silence in the void"),
            LyricsLine(15000L, "Waves of amber light rising"),
            LyricsLine(32000L, "Frequencies floating through the dark"),
            LyricsLine(58000L, "Weightless, reaching beyond"),
            LyricsLine(84000L, "Harmonics aligning in the silence"),
            LyricsLine(120000L, "Pure direct resonance"),
            LyricsLine(160000L, "Still horizons fading softly"),
            LyricsLine(210000L, "Drifting in infinite sound")
        )
    }

    override fun onCleared() {
        try {
            if (_isServiceBound.value) {
                app.unbindService(serviceConnection)
            }
        } catch (_: Exception) {}
        super.onCleared()
    }
}
