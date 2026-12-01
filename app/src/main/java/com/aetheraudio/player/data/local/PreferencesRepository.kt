package com.aetheraudio.player.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.aetheraudio.player.model.AppFontFamily
import com.aetheraudio.player.model.EqSettings
import com.aetheraudio.player.model.NowPlayingLayout
import com.aetheraudio.player.model.ResamplingRate
import com.aetheraudio.player.model.ThemeSettings
import com.aetheraudio.player.model.VisualMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "aether_preferences")

class PreferencesRepository(private val context: Context) {

    private object PreferencesKeys {
        val VISUAL_MODE = stringPreferencesKey("visual_mode")
        val LAYOUT_STYLE = stringPreferencesKey("layout_style")
        val FONT_FAMILY = stringPreferencesKey("font_family")
        val BIT_PERFECT_OUTPUT = booleanPreferencesKey("bit_perfect_output")
        val RESAMPLING_RATE = stringPreferencesKey("resampling_rate")
        val REPLAY_GAIN = booleanPreferencesKey("replay_gain")
        val GAPLESS_PLAYBACK = booleanPreferencesKey("gapless_playback")

        val EQ_BYPASSED = booleanPreferencesKey("eq_bypassed")
        val EQ_PRESET = stringPreferencesKey("eq_preset")
        val EQ_BANDS = stringPreferencesKey("eq_bands")
    }

    val themeSettingsFlow: Flow<ThemeSettings> = context.dataStore.data.map { prefs ->
        val visualModeStr = prefs[PreferencesKeys.VISUAL_MODE] ?: VisualMode.AMOLED_BLACK.name
        val layoutStyleStr = prefs[PreferencesKeys.LAYOUT_STYLE] ?: NowPlayingLayout.IMMERSIVE.name
        val fontFamilyStr = prefs[PreferencesKeys.FONT_FAMILY] ?: AppFontFamily.INTER.name
        val bitPerfect = prefs[PreferencesKeys.BIT_PERFECT_OUTPUT] ?: true
        val resamplingStr = prefs[PreferencesKeys.RESAMPLING_RATE] ?: ResamplingRate.NATIVE_DIRECT.name
        val replayGain = prefs[PreferencesKeys.REPLAY_GAIN] ?: true
        val gapless = prefs[PreferencesKeys.GAPLESS_PLAYBACK] ?: true

        ThemeSettings(
            visualMode = runCatching { VisualMode.valueOf(visualModeStr) }.getOrDefault(VisualMode.AMOLED_BLACK),
            layoutStyle = runCatching { NowPlayingLayout.valueOf(layoutStyleStr) }.getOrDefault(NowPlayingLayout.IMMERSIVE),
            fontFamily = runCatching { AppFontFamily.valueOf(fontFamilyStr) }.getOrDefault(AppFontFamily.INTER),
            bitPerfectOutput = bitPerfect,
            resamplingRate = runCatching { ResamplingRate.valueOf(resamplingStr) }.getOrDefault(ResamplingRate.NATIVE_DIRECT),
            replayGain = replayGain,
            gaplessPlayback = gapless
        )
    }

    val eqSettingsFlow: Flow<EqSettings> = context.dataStore.data.map { prefs ->
        val bypassed = prefs[PreferencesKeys.EQ_BYPASSED] ?: false
        val preset = prefs[PreferencesKeys.EQ_PRESET] ?: "Warm Acoustic"
        val bandsStr = prefs[PreferencesKeys.EQ_BANDS]
        val levels = if (!bandsStr.isNullOrBlank()) {
            bandsStr.split(",").mapNotNull { it.toFloatOrNull() }
        } else {
            listOf(0.5f, 1.2f, 2.5f, 1.8f, 0.4f, -0.6f, 0.8f, 2.2f, 3.4f, 1.5f)
        }
        val safeLevels = if (levels.size == 10) levels else List(10) { 0f }
        EqSettings(
            isBypassed = bypassed,
            activePreset = preset,
            bandLevels = safeLevels
        )
    }

    suspend fun updateVisualMode(mode: VisualMode) {
        context.dataStore.edit { it[PreferencesKeys.VISUAL_MODE] = mode.name }
    }

    suspend fun updateLayoutStyle(layout: NowPlayingLayout) {
        context.dataStore.edit { it[PreferencesKeys.LAYOUT_STYLE] = layout.name }
    }

    suspend fun updateFontFamily(font: AppFontFamily) {
        context.dataStore.edit { it[PreferencesKeys.FONT_FAMILY] = font.name }
    }

    suspend fun updateBitPerfectOutput(enabled: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.BIT_PERFECT_OUTPUT] = enabled }
    }

    suspend fun updateResamplingRate(rate: ResamplingRate) {
        context.dataStore.edit { it[PreferencesKeys.RESAMPLING_RATE] = rate.name }
    }

    suspend fun updateReplayGain(enabled: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.REPLAY_GAIN] = enabled }
    }

    suspend fun updateGaplessPlayback(enabled: Boolean) {
        context.dataStore.edit { it[PreferencesKeys.GAPLESS_PLAYBACK] = enabled }
    }

    suspend fun updateEqSettings(settings: EqSettings) {
        context.dataStore.edit {
            it[PreferencesKeys.EQ_BYPASSED] = settings.isBypassed
            it[PreferencesKeys.EQ_PRESET] = settings.activePreset
            it[PreferencesKeys.EQ_BANDS] = settings.bandLevels.joinToString(",")
        }
    }

    suspend fun resetAudioEngineDefaults() {
        context.dataStore.edit {
            it[PreferencesKeys.BIT_PERFECT_OUTPUT] = true
            it[PreferencesKeys.RESAMPLING_RATE] = ResamplingRate.NATIVE_DIRECT.name
            it[PreferencesKeys.REPLAY_GAIN] = true
            it[PreferencesKeys.GAPLESS_PLAYBACK] = true
            it[PreferencesKeys.EQ_BYPASSED] = false
            it[PreferencesKeys.EQ_PRESET] = "Audiophile Flat"
            it[PreferencesKeys.EQ_BANDS] = List(10) { "0.0" }.joinToString(",")
        }
    }
}
