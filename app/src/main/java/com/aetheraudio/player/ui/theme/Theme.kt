package com.aetheraudio.player.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import com.aetheraudio.player.model.AppFontFamily
import com.aetheraudio.player.model.VisualMode

@Composable
fun AetherAudioTheme(
    visualMode: VisualMode = VisualMode.AMOLED_BLACK,
    fontFamilyPref: AppFontFamily = AppFontFamily.INTER,
    content: @Composable () -> Unit
) {
    val bgColor = when (visualMode) {
        VisualMode.AMOLED_BLACK -> AmoledBlack
        VisualMode.DYNAMIC_ALBUM_ART -> VoidBlack
        VisualMode.NORDIC_FROST -> NordicFrostBg
        VisualMode.SEPIA_STUDIO -> SepiaStudioBg
    }

    val colorScheme = darkColorScheme(
        primary = AmberGold,
        secondary = IceBlue,
        background = bgColor,
        surface = DarkSurface,
        onPrimary = Color.Black,
        onSecondary = Color.Black,
        onBackground = TextPrimary,
        onSurface = TextPrimary
    )

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}

fun getAppFontFamily(pref: AppFontFamily): FontFamily {
    return when (pref) {
        AppFontFamily.ROBOTO_MONO -> FontFamily.Monospace
        AppFontFamily.INTER -> FontFamily.SansSerif
        AppFontFamily.SYSTEM_SANS -> FontFamily.Default
    }
}
