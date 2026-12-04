package com.aetheraudio.player.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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

    val appFont = getAppFontFamily(fontFamilyPref)
    val baseTypography = Typography()
    val customTypography = remember(appFont) {
        Typography(
            displayLarge = baseTypography.displayLarge.copy(fontFamily = appFont),
            displayMedium = baseTypography.displayMedium.copy(fontFamily = appFont),
            displaySmall = baseTypography.displaySmall.copy(fontFamily = appFont),
            headlineLarge = baseTypography.headlineLarge.copy(fontFamily = appFont),
            headlineMedium = baseTypography.headlineMedium.copy(fontFamily = appFont),
            headlineSmall = baseTypography.headlineSmall.copy(fontFamily = appFont),
            titleLarge = baseTypography.titleLarge.copy(fontFamily = appFont),
            titleMedium = baseTypography.titleMedium.copy(fontFamily = appFont),
            titleSmall = baseTypography.titleSmall.copy(fontFamily = appFont),
            bodyLarge = baseTypography.bodyLarge.copy(fontFamily = appFont),
            bodyMedium = baseTypography.bodyMedium.copy(fontFamily = appFont),
            bodySmall = baseTypography.bodySmall.copy(fontFamily = appFont),
            labelLarge = baseTypography.labelLarge.copy(fontFamily = appFont),
            labelMedium = baseTypography.labelMedium.copy(fontFamily = appFont),
            labelSmall = baseTypography.labelSmall.copy(fontFamily = appFont)
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = customTypography,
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

fun getVisualModeBackground(mode: VisualMode): Color {
    return when (mode) {
        VisualMode.AMOLED_BLACK -> AmoledBlack
        VisualMode.DYNAMIC_ALBUM_ART -> VoidBlack
        VisualMode.NORDIC_FROST -> NordicFrostBg
        VisualMode.SEPIA_STUDIO -> SepiaStudioBg
    }
}
