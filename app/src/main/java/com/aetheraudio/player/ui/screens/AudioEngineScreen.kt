package com.aetheraudio.player.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aetheraudio.player.model.AppFontFamily
import com.aetheraudio.player.model.EqSettings
import com.aetheraudio.player.model.NowPlayingLayout
import com.aetheraudio.player.model.ResamplingRate
import com.aetheraudio.player.model.ThemeSettings
import com.aetheraudio.player.model.VisualMode
import com.aetheraudio.player.ui.components.EqCurveVisualizer
import com.aetheraudio.player.ui.components.GlassCard
import com.aetheraudio.player.ui.components.GlassPill
import com.aetheraudio.player.ui.theme.AmberDark
import com.aetheraudio.player.ui.theme.AmberGold
import com.aetheraudio.player.ui.theme.GlassBorderColor
import com.aetheraudio.player.ui.theme.GlassBorderSubtle
import com.aetheraudio.player.ui.theme.GlassCardBackground
import com.aetheraudio.player.ui.theme.TextMuted
import com.aetheraudio.player.ui.theme.TextPrimary
import com.aetheraudio.player.ui.theme.TextSecondary
import com.aetheraudio.player.ui.theme.getVisualModeBackground

@Composable
fun AudioEngineScreen(
    themeSettings: ThemeSettings,
    eqSettings: EqSettings,
    isBitPerfectActive: Boolean,
    onBack: () -> Unit,
    onResetDefaults: () -> Unit,
    onToggleBitPerfect: (Boolean) -> Unit,
    onSelectResampling: (ResamplingRate) -> Unit,
    onBandPreview: (Int, Float) -> Unit,
    onBandsCommit: (List<Float>) -> Unit,
    onSelectPreset: (String) -> Unit,
    onToggleEqBypass: (Boolean) -> Unit,
    onToggleReplayGain: (Boolean) -> Unit,
    onToggleGapless: (Boolean) -> Unit,
    onSelectVisualMode: (VisualMode) -> Unit,
    onSelectLayout: (NowPlayingLayout) -> Unit,
    onSelectFontFamily: (AppFontFamily) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(getVisualModeBackground(themeSettings.visualMode))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // iOS Frosted Top Navigation Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color(0x551E242E))
                    .border(0.8.dp, GlassBorderSubtle, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = TextPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "AUDIO ENGINE & THEME",
                    color = TextPrimary,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )
                Text(
                    text = "Precision, without compromise.",
                    color = TextMuted,
                    fontSize = 11.5.sp
                )
            }

            // Reset to Default Button
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0x661F242C), CircleShape)
                    .border(0.8.dp, GlassBorderSubtle, CircleShape)
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onResetDefaults()
                    }
                    .padding(horizontal = 13.dp, vertical = 7.dp)
            ) {
                Text(
                    text = "Reset",
                    color = TextSecondary,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 1. HARDWARE PIPELINE CARD
        EngineCard(
            icon = Icons.Filled.DeveloperBoard,
            title = "Hardware Pipeline"
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Bit-Perfect Output",
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Direct USB DAC mixer bypass (API 34+)",
                        color = TextMuted,
                        fontSize = 11.5.sp
                    )
                }

                Switch(
                    checked = themeSettings.bitPerfectOutput,
                    onCheckedChange = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleBitPerfect(it)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = AmberGold,
                        uncheckedThumbColor = TextSecondary,
                        uncheckedTrackColor = Color(0xFF232933),
                        uncheckedBorderColor = Color.Transparent
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            val statusText = if (isBitPerfectActive) "ACTIVE • USB DAC BYPASS" else "READY • 32-BIT FLOAT PIPELINE"
            GlassPill(
                text = statusText,
                textColor = if (isBitPerfectActive) AmberGold else TextSecondary,
                backgroundColor = Color(0x66241E15),
                borderColor = if (isBitPerfectActive) AmberDark else GlassBorderSubtle
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Resampling",
                color = TextSecondary,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(Color(0x770D1117), CircleShape)
                    .border(0.8.dp, GlassBorderSubtle, CircleShape)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ResamplingRate.values().forEach { rate ->
                    val isSelected = themeSettings.resamplingRate == rate
                    SegmentedPill(
                        text = rate.title,
                        isSelected = isSelected,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectResampling(rate)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 2. 10-BAND EQ CARD
        EngineCard(
            icon = Icons.Filled.Equalizer,
            title = "10-Band EQ",
            trailingContent = {
                Text(
                    text = if (eqSettings.isBypassed) "BYPASSED" else eqSettings.activePreset.uppercase(),
                    color = if (eqSettings.isBypassed) TextMuted else AmberGold,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp
                )
            }
        ) {
            EqCurveVisualizer(
                bandLevels = eqSettings.bandLevels,
                onBandPreview = onBandPreview,
                onBandsCommit = onBandsCommit,
                isBypassed = eqSettings.isBypassed
            )

            Spacer(modifier = Modifier.height(14.dp))

            val presets = listOf("Audiophile Flat", "Warm Acoustic", "Studio Reference", "Bass Precision")
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presets.take(2).forEach { preset ->
                        ChipPill(
                            text = preset,
                            isSelected = eqSettings.activePreset == preset && !eqSettings.isBypassed,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectPreset(preset)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presets.takeLast(2).forEach { preset ->
                        ChipPill(
                            text = preset,
                            isSelected = eqSettings.activePreset == preset && !eqSettings.isBypassed,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectPreset(preset)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Pure Direct Bypass",
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Disable all DSP for raw signal path",
                        color = TextMuted,
                        fontSize = 11.5.sp
                    )
                }
                Switch(
                    checked = eqSettings.isBypassed,
                    onCheckedChange = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleEqBypass(it)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = AmberGold,
                        uncheckedThumbColor = TextSecondary,
                        uncheckedTrackColor = Color(0xFF232933),
                        uncheckedBorderColor = Color.Transparent
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 3. AUDIO FEATURES CARD
        EngineCard(
            icon = Icons.AutoMirrored.Filled.VolumeUp,
            title = "Audio Features"
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "ReplayGain",
                        color = TextPrimary,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "EBU R128",
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                }
                Switch(
                    checked = themeSettings.replayGain,
                    onCheckedChange = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleReplayGain(it)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = AmberGold,
                        uncheckedThumbColor = TextSecondary,
                        uncheckedTrackColor = Color(0xFF232933),
                        uncheckedBorderColor = Color.Transparent
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Gapless Playback",
                    color = TextPrimary,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Medium
                )
                Switch(
                    checked = themeSettings.gaplessPlayback,
                    onCheckedChange = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleGapless(it)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = AmberGold,
                        uncheckedThumbColor = TextSecondary,
                        uncheckedTrackColor = Color(0xFF232933),
                        uncheckedBorderColor = Color.Transparent
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 4. UI & THEME CARD
        EngineCard(
            icon = Icons.Filled.Palette,
            title = "UI & Theme"
        ) {
            Text(
                text = "Visual Mode",
                color = TextSecondary,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VisualMode.values().take(2).forEach { mode ->
                        ChipPill(
                            text = mode.title,
                            isSelected = themeSettings.visualMode == mode,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectVisualMode(mode)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VisualMode.values().takeLast(2).forEach { mode ->
                        ChipPill(
                            text = mode.title,
                            isSelected = themeSettings.visualMode == mode,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectVisualMode(mode)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0x5514181E))
                        .border(0.8.dp, GlassBorderSubtle, RoundedCornerShape(14.dp))
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val next = when (themeSettings.layoutStyle) {
                                NowPlayingLayout.IMMERSIVE -> NowPlayingLayout.WAVEFORM_MINIMALIST
                                NowPlayingLayout.WAVEFORM_MINIMALIST -> NowPlayingLayout.CLASSIC_VINYL
                                NowPlayingLayout.CLASSIC_VINYL -> NowPlayingLayout.IMMERSIVE
                            }
                            onSelectLayout(next)
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "Player Layout",
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = themeSettings.layoutStyle.title,
                            color = TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Filled.ChevronRight,
                            contentDescription = "Change",
                            tint = AmberGold,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0x5514181E))
                        .border(0.8.dp, GlassBorderSubtle, RoundedCornerShape(14.dp))
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val next = when (themeSettings.fontFamily) {
                                AppFontFamily.INTER -> AppFontFamily.SYSTEM_SANS
                                AppFontFamily.SYSTEM_SANS -> AppFontFamily.ROBOTO_MONO
                                AppFontFamily.ROBOTO_MONO -> AppFontFamily.INTER
                            }
                            onSelectFontFamily(next)
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "Font Family",
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = themeSettings.fontFamily.title,
                            color = TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Filled.ChevronRight,
                            contentDescription = "Change",
                            tint = AmberGold,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun EngineCard(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    trailingContent: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit
) {
    GlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        backgroundColor = GlassCardBackground,
        borderColor = GlassBorderColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = AmberGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = title,
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                trailingContent?.invoke()
            }
            content()
        }
    }
}

@Composable
private fun SegmentedPill(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(
                if (isSelected) Color(0x40E5A95D) else Color.Transparent,
                CircleShape
            )
            .then(
                if (isSelected) {
                    Modifier.border(0.8.dp, AmberGold.copy(alpha = 0.6f), CircleShape)
                } else Modifier
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (isSelected) AmberGold else TextSecondary,
            fontSize = 11.5.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
private fun ChipPill(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(
                if (isSelected) Color(0x33E5A95D) else Color(0x66181D24),
                CircleShape
            )
            .border(
                width = 0.9.dp,
                brush = if (isSelected) {
                    Brush.verticalGradient(listOf(AmberGold, AmberDark))
                } else {
                    Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.14f), GlassBorderSubtle))
                },
                shape = CircleShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (isSelected) AmberGold else TextSecondary,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1
        )
    }
}
