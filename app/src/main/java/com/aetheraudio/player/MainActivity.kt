package com.aetheraudio.player

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import com.aetheraudio.player.ui.screens.AudioEngineScreen
import com.aetheraudio.player.ui.screens.FoldersScreen
import com.aetheraudio.player.ui.screens.LibraryScreen
import com.aetheraudio.player.ui.screens.LyricsDialog
import com.aetheraudio.player.ui.screens.NowPlayingScreen
import com.aetheraudio.player.ui.screens.QueueBottomSheet
import com.aetheraudio.player.ui.screens.SearchScreen
import com.aetheraudio.player.ui.screens.SleepTimerDialog
import com.aetheraudio.player.ui.screens.SpeedControlSheet
import com.aetheraudio.player.ui.theme.AetherAudioTheme
import com.aetheraudio.player.ui.theme.getVisualModeBackground
import com.aetheraudio.player.ui.viewmodel.PlayerViewModel

enum class CurrentScreen {
    LIBRARY,
    NOW_PLAYING,
    AUDIO_ENGINE,
    FOLDERS,
    SEARCH
}

class MainActivity : ComponentActivity() {

    private val viewModel: PlayerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            val themeSettings by viewModel.themeSettings.collectAsState()
            val eqSettings by viewModel.eqSettings.collectAsState()
            val playbackState by viewModel.playbackState.collectAsState()
            val allTracks by viewModel.allTracks.collectAsState()
            val allAlbums by viewModel.allAlbums.collectAsState()
            val recentFolders by viewModel.recentFolders.collectAsState()
            val totalTrackCount by viewModel.totalTrackCount.collectAsState()
            val totalSizeBytes by viewModel.totalSizeBytes.collectAsState()
            val searchQuery by viewModel.searchQuery.collectAsState()
            val searchResults by viewModel.searchResults.collectAsState()
            val filterChip by viewModel.selectedFilterChip.collectAsState()
            val lyrics by viewModel.currentLyrics.collectAsState()

            val screenStack = remember { mutableStateListOf(CurrentScreen.LIBRARY) }
            val currentScreen = screenStack.lastOrNull() ?: CurrentScreen.LIBRARY

            fun navigateTo(screen: CurrentScreen) {
                if (screen == CurrentScreen.LIBRARY) {
                    screenStack.clear()
                    screenStack.add(CurrentScreen.LIBRARY)
                } else if (screenStack.lastOrNull() != screen) {
                    screenStack.add(screen)
                }
            }

            fun popBack() {
                if (screenStack.size > 1) {
                    screenStack.removeAt(screenStack.lastIndex)
                }
            }

            var showLyricsDialog by remember { mutableStateOf(false) }
            var showSleepTimerDialog by remember { mutableStateOf(false) }
            var showQueueSheet by remember { mutableStateOf(false) }
            var showSpeedSheet by remember { mutableStateOf(false) }

            // Intercept system Back button / gesture so the app navigates back properly instead of closing!
            val hasBackAction = showLyricsDialog ||
                showSleepTimerDialog ||
                showQueueSheet ||
                showSpeedSheet ||
                (currentScreen == CurrentScreen.LIBRARY && searchQuery.isNotEmpty()) ||
                screenStack.size > 1

            BackHandler(enabled = hasBackAction) {
                when {
                    showLyricsDialog -> showLyricsDialog = false
                    showSleepTimerDialog -> showSleepTimerDialog = false
                    showQueueSheet -> showQueueSheet = false
                    showSpeedSheet -> showSpeedSheet = false
                    currentScreen == CurrentScreen.LIBRARY && searchQuery.isNotEmpty() -> {
                        viewModel.setSearchQuery("")
                    }
                    screenStack.size > 1 -> popBack()
                }
            }

            // Runtime Permissions Request
            val permissionLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestMultiplePermissions()
            ) { results ->
                val allGranted = results.values.all { it }
                if (allGranted) {
                    viewModel.scanAudioFiles()
                }
            }

            LaunchedEffect(Unit) {
                val permissionsToRequest = mutableListOf<String>()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    if (ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.READ_MEDIA_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                        permissionsToRequest.add(Manifest.permission.READ_MEDIA_AUDIO)
                    }
                    if (ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                        permissionsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
                    }
                } else {
                    if (ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                        permissionsToRequest.add(Manifest.permission.READ_EXTERNAL_STORAGE)
                    }
                }

                if (permissionsToRequest.isNotEmpty()) {
                    permissionLauncher.launch(permissionsToRequest.toTypedArray())
                }
            }

            AetherAudioTheme(
                visualMode = themeSettings.visualMode,
                fontFamilyPref = themeSettings.fontFamily
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(getVisualModeBackground(themeSettings.visualMode))
                ) {
                    AnimatedContent(
                        targetState = currentScreen,
                        transitionSpec = {
                            if (targetState == CurrentScreen.LIBRARY) {
                                (slideInHorizontally(tween(260)) { -it / 4 } + fadeIn(tween(220))) togetherWith
                                    (slideOutHorizontally(tween(260)) { it / 3 } + fadeOut(tween(180)))
                            } else {
                                (slideInHorizontally(tween(260)) { it / 3 } + fadeIn(tween(220))) togetherWith
                                    (slideOutHorizontally(tween(260)) { -it / 4 } + fadeOut(tween(180)))
                            }
                        },
                        label = "iosNavigationTransition"
                    ) { screen ->
                        when (screen) {
                            CurrentScreen.LIBRARY -> {
                                LibraryScreen(
                                    totalTracksCount = totalTrackCount,
                                    totalSizeBytes = totalSizeBytes,
                                    recentFolders = recentFolders,
                                    allAlbums = allAlbums,
                                    allTracks = allTracks,
                                    playbackState = playbackState,
                                    themeSettings = themeSettings,
                                    searchQuery = searchQuery,
                                    selectedFilterChip = filterChip,
                                    onSearchChange = viewModel::setSearchQuery,
                                    onSelectFilterChip = viewModel::setFilterChip,
                                    onAlbumClick = { album ->
                                        val albumTracks = allTracks.filter { it.albumId == album.id }
                                        if (albumTracks.isNotEmpty()) {
                                            viewModel.playTrack(albumTracks.first(), albumTracks)
                                            navigateTo(CurrentScreen.NOW_PLAYING)
                                        }
                                    },
                                    onFolderClick = { folder ->
                                        val folderTracks = allTracks.filter { it.folderPath == folder.folderPath }
                                        if (folderTracks.isNotEmpty()) {
                                            viewModel.playTrack(folderTracks.first(), folderTracks)
                                            navigateTo(CurrentScreen.NOW_PLAYING)
                                        }
                                    },
                                    onTrackClick = { track ->
                                        viewModel.playTrack(track, allTracks)
                                        navigateTo(CurrentScreen.NOW_PLAYING)
                                    },
                                    onMiniPlayerClick = {
                                        navigateTo(CurrentScreen.NOW_PLAYING)
                                    },
                                    onTogglePlayPause = viewModel::togglePlayPause,
                                    onSkipNext = viewModel::skipNext,
                                    onNavigateTab = { tab ->
                                        when (tab) {
                                            "Library" -> navigateTo(CurrentScreen.LIBRARY)
                                            "Folders" -> navigateTo(CurrentScreen.FOLDERS)
                                            "Search" -> navigateTo(CurrentScreen.SEARCH)
                                            "Audio Engine", "Settings" -> navigateTo(CurrentScreen.AUDIO_ENGINE)
                                        }
                                    }
                                )
                            }

                            CurrentScreen.NOW_PLAYING -> {
                                NowPlayingScreen(
                                    playbackState = playbackState,
                                    themeSettings = themeSettings,
                                    onBack = { popBack() },
                                    onNavigateToAudioEngine = { navigateTo(CurrentScreen.AUDIO_ENGINE) },
                                    onTogglePlayPause = viewModel::togglePlayPause,
                                    onSeekTo = viewModel::seekTo,
                                    onSkipBack10 = viewModel::skipBack10,
                                    onSkipForward10 = viewModel::skipForward10,
                                    onSkipPrevious = viewModel::skipPrevious,
                                    onSkipNext = viewModel::skipNext,
                                    onToggleShuffle = viewModel::toggleShuffle,
                                    onCycleRepeat = viewModel::cycleRepeatMode,
                                    onOpenEq = { navigateTo(CurrentScreen.AUDIO_ENGINE) },
                                    onOpenSpeed = { showSpeedSheet = true },
                                    onOpenLyrics = { showLyricsDialog = true },
                                    onOpenSleepTimer = { showSleepTimerDialog = true },
                                    onOpenQueue = { showQueueSheet = true }
                                )
                            }

                            CurrentScreen.AUDIO_ENGINE -> {
                                AudioEngineScreen(
                                    themeSettings = themeSettings,
                                    eqSettings = eqSettings,
                                    isBitPerfectActive = playbackState.isBitPerfectActive,
                                    onBack = { popBack() },
                                    onResetDefaults = viewModel::resetAudioEngineDefaults,
                                    onToggleBitPerfect = viewModel::setBitPerfectOutput,
                                    onSelectResampling = viewModel::setResamplingRate,
                                    onBandPreview = viewModel::previewEqBand,
                                    onBandsCommit = viewModel::commitEqBands,
                                    onSelectPreset = viewModel::setEqPreset,
                                    onToggleEqBypass = viewModel::toggleEqBypass,
                                    onToggleReplayGain = viewModel::setReplayGain,
                                    onToggleGapless = viewModel::setGaplessPlayback,
                                    onSelectVisualMode = viewModel::setVisualMode,
                                    onSelectLayout = viewModel::setNowPlayingLayout,
                                    onSelectFontFamily = viewModel::setFontFamily
                                )
                            }

                            CurrentScreen.FOLDERS -> {
                                FoldersScreen(
                                    folders = recentFolders,
                                    onFolderClick = { folder ->
                                        val folderTracks = allTracks.filter { it.folderPath == folder.folderPath }
                                        if (folderTracks.isNotEmpty()) {
                                            viewModel.playTrack(folderTracks.first(), folderTracks)
                                            navigateTo(CurrentScreen.NOW_PLAYING)
                                        }
                                    },
                                    onExcludeFolder = viewModel::excludeFolder,
                                    onBack = { popBack() }
                                )
                            }

                            CurrentScreen.SEARCH -> {
                                SearchScreen(
                                    searchQuery = searchQuery,
                                    searchResults = searchResults,
                                    onQueryChange = viewModel::setSearchQuery,
                                    onTrackClick = { track ->
                                        viewModel.playTrack(track, allTracks)
                                        navigateTo(CurrentScreen.NOW_PLAYING)
                                    },
                                    onBack = { popBack() }
                                )
                            }
                        }
                    }

                    // Modals & Sheets
                    if (showLyricsDialog) {
                        LyricsDialog(
                            lyrics = lyrics,
                            currentPositionMs = playbackState.currentPositionMs,
                            onSeekTo = viewModel::seekTo,
                            onDismiss = { showLyricsDialog = false }
                        )
                    }

                    if (showSleepTimerDialog) {
                        SleepTimerDialog(
                            currentRemainingSec = playbackState.sleepTimerRemainingSeconds,
                            onSetTimer = viewModel::setSleepTimer,
                            onDismiss = { showSleepTimerDialog = false }
                        )
                    }

                    if (showQueueSheet) {
                        QueueBottomSheet(
                            queue = playbackState.queue.ifEmpty { allTracks },
                            currentTrackIndex = playbackState.queueIndex,
                            onTrackClick = { track ->
                                viewModel.playTrack(track, playbackState.queue.ifEmpty { allTracks })
                            },
                            onDismiss = { showQueueSheet = false }
                        )
                    }

                    if (showSpeedSheet) {
                        SpeedControlSheet(
                            currentSpeed = playbackState.playbackSpeed,
                            onSpeedChange = viewModel::setPlaybackSpeed,
                            onDismiss = { showSpeedSheet = false }
                        )
                    }
                }
            }
        }
    }
}
