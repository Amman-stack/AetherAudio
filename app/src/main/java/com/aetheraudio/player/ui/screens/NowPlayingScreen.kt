package com.aetheraudio.player.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player
import com.aetheraudio.player.model.NowPlayingLayout
import com.aetheraudio.player.model.PlaybackState
import com.aetheraudio.player.model.ThemeSettings
import com.aetheraudio.player.model.VisualMode
import com.aetheraudio.player.ui.components.AlbumArtwork
import com.aetheraudio.player.ui.components.AmbientGlow
import com.aetheraudio.player.ui.components.GlassCard
import com.aetheraudio.player.ui.components.WaveformSeekBar
import com.aetheraudio.player.ui.theme.AmberGold
import com.aetheraudio.player.ui.theme.GlassBorderColor
import com.aetheraudio.player.ui.theme.GlassBorderSubtle
import com.aetheraudio.player.ui.theme.GlassCardBackground
import com.aetheraudio.player.ui.theme.IceBlue
import com.aetheraudio.player.ui.theme.TextMuted
import com.aetheraudio.player.ui.theme.TextPrimary
import com.aetheraudio.player.ui.theme.TextSecondary
import com.aetheraudio.player.ui.theme.getVisualModeBackground
import kotlin.math.abs

@Composable
fun NowPlayingScreen(
    playbackState: PlaybackState,
    themeSettings: ThemeSettings,
    onBack: () -> Unit,
    onNavigateToAudioEngine: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSkipBack10: () -> Unit,
    onSkipForward10: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSkipNext: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onOpenEq: () -> Unit,
    onOpenSpeed: () -> Unit,
    onOpenLyrics: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onOpenQueue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val track = playbackState.currentTrack
    val title = track?.title ?: "Weightless"
    val artist = track?.artist ?: "Aether"
    val album = track?.album ?: "Still Horizons"

    var paletteColor by remember(track?.albumId) { mutableStateOf(AmberGold) }
    val targetGlowColor = when (themeSettings.visualMode) {
        VisualMode.DYNAMIC_ALBUM_ART -> paletteColor
        VisualMode.NORDIC_FROST -> IceBlue
        VisualMode.SEPIA_STUDIO -> Color(0xFFD48B4B)
        VisualMode.AMOLED_BLACK -> AmberGold
    }
    val glowColor by animateColorAsState(
        targetValue = targetGlowColor,
        animationSpec = tween(700),
        label = "glowColor"
    )

    val specsText = if (track != null) {
        val bitPerfectStr = if (playbackState.isBitPerfectActive) " • Bit-Perfect Direct" else " • Direct"
        "${track.formatBadge} • ${track.bitDepth}-bit / ${track.sampleRate / 1000} kHz$bitPerfectStr • %,d kbps".format(track.bitrate)
    } else {
        "FLAC • 24-bit / 96 kHz • Bit-Perfect Direct • 2,304 kbps"
    }

    val isVinyl = themeSettings.layoutStyle == NowPlayingLayout.CLASSIC_VINYL
    val infiniteTransition = rememberInfiniteTransition(label = "vinylSpin")
    val vinylAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "vinylRotation"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(getVisualModeBackground(themeSettings.visualMode))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Dynamic Ambient Radial Glow behind album artwork
        AmbientGlow(
            color = glowColor,
            modifier = Modifier
                .fillMaxWidth()
                .height(440.dp)
                .align(Alignment.TopCenter)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // iPhone-style sheet drag indicator pill
                Box(
                    modifier = Modifier
                        .padding(top = 8.dp, bottom = 6.dp)
                        .size(width = 38.dp, height = 4.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.25f))
                )

                // 1. Top Liquid Glass Pill Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .clip(CircleShape)
                        .background(Color(0x8814181E), CircleShape)
                        .border(
                            0.8.dp,
                            Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.22f), GlassBorderSubtle)
                            ),
                            CircleShape
                        )
                        .padding(horizontal = 6.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowDown,
                            contentDescription = "Minimize",
                            tint = TextPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Text(
                        text = "NOW PLAYING",
                        color = TextPrimary,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.8.sp
                    )

                    IconButton(onClick = onNavigateToAudioEngine) {
                        Icon(
                            imageVector = Icons.Filled.Palette,
                            contentDescription = "Theme & Engine",
                            tint = AmberGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // 2. Artwork Card (scales smoothly like Apple Music when playing vs paused!)
            val artScale by animateFloatAsState(
                targetValue = if (playbackState.isPlaying) 1.0f else 0.94f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                ),
                label = "artScale"
            )

            val artShape = if (isVinyl) CircleShape else RoundedCornerShape(26.dp)

            Box(
                modifier = Modifier
                    .scale(artScale)
                    .fillMaxWidth(if (themeSettings.layoutStyle == NowPlayingLayout.WAVEFORM_MINIMALIST) 0.78f else 0.88f)
                    .aspectRatio(1f)
                    .shadow(elevation = 30.dp, shape = artShape, spotColor = glowColor)
                    .clip(artShape)
                    .background(Color(0xFF14181E))
                    .border(1.dp, GlassBorderColor, artShape)
                    .then(
                        if (isVinyl && playbackState.isPlaying) Modifier.rotate(vinylAngle) else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                AlbumArtwork(
                    albumId = track?.albumId,
                    contentDescription = album,
                    modifier = Modifier.fillMaxSize(),
                    onDominantColorExtracted = { extracted ->
                        paletteColor = extracted
                    }
                )
                if (isVinyl) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(Color(0xDD07090C))
                            .border(2.dp, AmberGold.copy(alpha = 0.6f), CircleShape)
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // 3. Track Title, Artist / Album & Audio Specs Pill
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    color = TextPrimary,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = "$artist   /   $album",
                    color = TextSecondary,
                    fontSize = 14.5.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0x991E242E), CircleShape)
                            .border(0.8.dp, GlassBorderSubtle, CircleShape)
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = specsText,
                            color = AmberGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.3.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Live speed badge pill if != 1.0x
                    if (abs(playbackState.playbackSpeed - 1.0f) >= 0.02f) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0x3382B8E6), CircleShape)
                                .border(0.8.dp, IceBlue.copy(alpha = 0.6f), CircleShape)
                                .clickable(onClick = onOpenSpeed)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "%.2f×".format(playbackState.playbackSpeed),
                                color = IceBlue,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 4. Interactive Waveform Seekbar
            WaveformSeekBar(
                currentPositionMs = playbackState.currentPositionMs,
                durationMs = playbackState.durationMs,
                onSeekTo = onSeekTo,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // 5. iOS Transport Controls (Shuffle, Prev, -10s, Play/Pause, +10s, Next, Repeat)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleShuffle()
                }) {
                    Icon(
                        imageVector = Icons.Filled.Shuffle,
                        contentDescription = "Shuffle",
                        tint = if (playbackState.isShuffle) AmberGold else TextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSkipPrevious()
                }) {
                    Icon(
                        imageVector = Icons.Filled.SkipPrevious,
                        contentDescription = "Previous Track",
                        tint = TextPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }

                IconButton(onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSkipBack10()
                }) {
                    Icon(
                        imageVector = Icons.Filled.Replay10,
                        contentDescription = "Rewind 10s",
                        tint = TextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                val playPauseScale by animateFloatAsState(
                    targetValue = if (playbackState.isPlaying) 1.0f else 0.95f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "playScale"
                )

                Box(
                    modifier = Modifier
                        .scale(playPauseScale)
                        .size(72.dp)
                        .shadow(22.dp, CircleShape, spotColor = glowColor)
                        .clip(CircleShape)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFF423221), Color(0xFF1E1914))
                            )
                        )
                        .border(1.4.dp, AmberGold.copy(alpha = 0.6f), CircleShape)
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onTogglePlayPause()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (playbackState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (playbackState.isPlaying) "Pause" else "Play",
                        tint = AmberGold,
                        modifier = Modifier.size(36.dp)
                    )
                }

                IconButton(onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSkipForward10()
                }) {
                    Icon(
                        imageVector = Icons.Filled.Forward10,
                        contentDescription = "Fast Forward 10s",
                        tint = TextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                IconButton(onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSkipNext()
                }) {
                    Icon(
                        imageVector = Icons.Filled.SkipNext,
                        contentDescription = "Next Track",
                        tint = TextPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }

                IconButton(onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onCycleRepeat()
                }) {
                    val repeatIcon = if (playbackState.repeatMode == Player.REPEAT_MODE_ONE) {
                        Icons.Filled.RepeatOne
                    } else {
                        Icons.Filled.Repeat
                    }
                    val isRepeatActive = playbackState.repeatMode != Player.REPEAT_MODE_OFF
                    Icon(
                        imageVector = repeatIcon,
                        contentDescription = "Repeat",
                        tint = if (isRepeatActive) AmberGold else TextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // 6. Bottom iOS Liquid Glass Action Dock (EQ / DSP, Speed, Lyrics, Sleep, Queue)
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
                shape = RoundedCornerShape(24.dp),
                backgroundColor = GlassCardBackground,
                borderColor = GlassBorderColor
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp, horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    QuickActionDockItem(
                        icon = Icons.Filled.Equalizer,
                        label = "EQ / DSP",
                        isActive = true,
                        onClick = onOpenEq
                    )
                    val speedModified = abs(playbackState.playbackSpeed - 1.0f) >= 0.02f
                    QuickActionDockItem(
                        icon = Icons.Filled.Speed,
                        label = if (speedModified) "%.2f×".format(playbackState.playbackSpeed) else "Speed",
                        isActive = speedModified,
                        onClick = onOpenSpeed
                    )
                    QuickActionDockItem(
                        icon = Icons.Filled.FormatQuote,
                        label = "Lyrics",
                        isActive = false,
                        onClick = onOpenLyrics
                    )
                    QuickActionDockItem(
                        icon = Icons.Filled.NightsStay,
                        label = if (playbackState.sleepTimerRemainingSeconds > 0) {
                            "${playbackState.sleepTimerRemainingSeconds / 60}m"
                        } else "Sleep",
                        isActive = playbackState.sleepTimerRemainingSeconds > 0,
                        onClick = onOpenSleepTimer
                    )
                    QuickActionDockItem(
                        icon = Icons.AutoMirrored.Filled.QueueMusic,
                        label = "Queue",
                        isActive = false,
                        onClick = onOpenQueue
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionDockItem(
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isActive) AmberGold else TextMuted,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = if (isActive) AmberGold else TextMuted,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}
