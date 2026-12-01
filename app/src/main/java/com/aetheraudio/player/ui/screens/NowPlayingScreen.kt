package com.aetheraudio.player.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Shuffle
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player
import com.aetheraudio.player.R
import com.aetheraudio.player.model.PlaybackState
import com.aetheraudio.player.ui.components.AmbientGlow
import com.aetheraudio.player.ui.components.GlassCard
import com.aetheraudio.player.ui.components.WaveformSeekBar
import com.aetheraudio.player.ui.theme.AmberGold
import com.aetheraudio.player.ui.theme.AmberGlow
import com.aetheraudio.player.ui.theme.GlassBorderColor
import com.aetheraudio.player.ui.theme.GlassBorderSubtle
import com.aetheraudio.player.ui.theme.GlassCardBackground
import com.aetheraudio.player.ui.theme.IceBlue
import com.aetheraudio.player.ui.theme.TextMuted
import com.aetheraudio.player.ui.theme.TextPrimary
import com.aetheraudio.player.ui.theme.TextSecondary

@Composable
fun NowPlayingScreen(
    playbackState: PlaybackState,
    onBack: () -> Unit,
    onNavigateToAudioEngine: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSkipBack10: () -> Unit,
    onSkipForward10: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onOpenEq: () -> Unit,
    onOpenLyrics: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onOpenQueue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val track = playbackState.currentTrack
    val title = track?.title ?: "Weightless"
    val artist = track?.artist ?: "Aether"
    val album = track?.album ?: "Still Horizons"

    val specsText = if (track != null) {
        val bitPerfectStr = if (playbackState.isBitPerfectActive) " • Bit-Perfect Direct" else " • Direct"
        "${track.formatBadge} • ${track.bitDepth}-bit / ${track.sampleRate / 1000} kHz$bitPerfectStr • %,d kbps".format(track.bitrate)
    } else {
        "FLAC • 24-bit / 96 kHz • Bit-Perfect Direct • 2,304 kbps"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF07090C))
            .statusBarsPadding()
    ) {
        // Soft Ambient radial glow behind album art
        AmbientGlow(
            color = AmberGold,
            modifier = Modifier
                .fillMaxWidth()
                .height(420.dp)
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
            // 1. Top Pill Navigation Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 16.dp)
                    .clip(CircleShape)
                    .background(Color(0x8014181E), CircleShape)
                    .border(1.dp, GlassBorderSubtle, CircleShape)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Text(
                    text = "NOW PLAYING",
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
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

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Large Rounded-Corner (24.dp) Album Art Card
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .aspectRatio(1f)
                    .shadow(elevation = 28.dp, shape = RoundedCornerShape(24.dp), spotColor = AmberGold)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF14181E))
                    .border(1.dp, GlassBorderColor, RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.album_art_placeholder),
                    contentDescription = "Album Artwork",
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(26.dp))

            // 3. Track Info: Title & Subtitle
            Text(
                text = title,
                color = TextPrimary,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "$artist   /   $album",
                color = TextSecondary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Glass Pill Specs Badge
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0x991E242E), CircleShape)
                    .border(1.dp, GlassBorderSubtle, CircleShape)
                    .padding(horizontal = 16.dp, vertical = 7.dp)
            ) {
                Text(
                    text = specsText,
                    color = AmberGold,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.4.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 4. Interactive Waveform Seekbar
            WaveformSeekBar(
                currentPositionMs = playbackState.currentPositionMs,
                durationMs = playbackState.durationMs,
                onSeekTo = onSeekTo,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            Spacer(modifier = Modifier.height(28.dp))

            // 5. Transport Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Shuffle
                IconButton(onClick = onToggleShuffle) {
                    Icon(
                        imageVector = Icons.Filled.Shuffle,
                        contentDescription = "Shuffle",
                        tint = if (playbackState.isShuffle) AmberGold else TextMuted,
                        modifier = Modifier.size(22.dp)
                    )
                }

                // Skip Back 10s
                IconButton(onClick = onSkipBack10) {
                    Icon(
                        imageVector = Icons.Filled.Replay10,
                        contentDescription = "Rewind 10s",
                        tint = TextPrimary,
                        modifier = Modifier.size(26.dp)
                    )
                }

                // Center Glowing Circular Play/Pause Button
                val playPauseScale by animateFloatAsState(
                    targetValue = if (playbackState.isPlaying) 1.0f else 0.96f,
                    animationSpec = spring(),
                    label = "playScale"
                )

                Box(
                    modifier = Modifier
                        .scale(playPauseScale)
                        .size(72.dp)
                        .shadow(20.dp, CircleShape, spotColor = AmberGold)
                        .clip(CircleShape)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFF3B2E20), Color(0xFF1F1914))
                            )
                        )
                        .border(1.5.dp, AmberGold.copy(alpha = 0.5f), CircleShape)
                        .clickable(onClick = onTogglePlayPause),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (playbackState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (playbackState.isPlaying) "Pause" else "Play",
                        tint = AmberGold,
                        modifier = Modifier.size(36.dp)
                    )
                }

                // Skip Forward 10s
                IconButton(onClick = onSkipForward10) {
                    Icon(
                        imageVector = Icons.Filled.Forward10,
                        contentDescription = "Fast Forward 10s",
                        tint = TextPrimary,
                        modifier = Modifier.size(26.dp)
                    )
                }

                // Repeat Mode
                IconButton(onClick = onCycleRepeat) {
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
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            // 6. Bottom Glass Dock: 4 Quick Actions (EQ / DSP, Lyrics, Sleep Timer, Queue)
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(22.dp),
                backgroundColor = GlassCardBackground,
                borderColor = GlassBorderColor
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    QuickActionDockItem(
                        icon = Icons.Filled.Equalizer,
                        label = "EQ / DSP",
                        isActive = true,
                        onClick = onOpenEq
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
                        } else "Sleep Timer",
                        isActive = playbackState.sleepTimerRemainingSeconds > 0,
                        onClick = onOpenSleepTimer
                    )
                    QuickActionDockItem(
                        icon = Icons.Filled.QueueMusic,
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
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp),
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
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
