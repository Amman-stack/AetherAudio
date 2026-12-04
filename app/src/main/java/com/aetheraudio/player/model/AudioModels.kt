package com.aetheraudio.player.model

data class Album(
    val id: Long,
    val title: String,
    val artist: String,
    val trackCount: Int,
    val formatBadge: String = "FLAC",
    val artworkUri: String? = null
)

data class FolderItem(
    val folderPath: String,
    val folderName: String,
    val trackCount: Int,
    val artworkUri: String? = null
)

data class LyricsLine(
    val timeMs: Long,
    val text: String
)

enum class VisualMode(val title: String) {
    AMOLED_BLACK("AMOLED Black"),
    DYNAMIC_ALBUM_ART("Dynamic Album Art"),
    NORDIC_FROST("Nordic Frost"),
    SEPIA_STUDIO("Sepia Studio")
}

enum class NowPlayingLayout(val title: String) {
    IMMERSIVE("Immersive"),
    WAVEFORM_MINIMALIST("Waveform Minimalist"),
    CLASSIC_VINYL("Classic Vinyl")
}

enum class AppFontFamily(val title: String) {
    INTER("Inter"),
    SYSTEM_SANS("System Sans"),
    ROBOTO_MONO("Roboto Mono")
}

enum class ResamplingRate(val title: String, val rateHz: Int) {
    NATIVE_DIRECT("Native Direct", 0),
    RATE_96K("96 kHz", 96000),
    RATE_192K("192 kHz", 192000)
}

data class ThemeSettings(
    val visualMode: VisualMode = VisualMode.AMOLED_BLACK,
    val layoutStyle: NowPlayingLayout = NowPlayingLayout.IMMERSIVE,
    val fontFamily: AppFontFamily = AppFontFamily.INTER,
    val bitPerfectOutput: Boolean = true,
    val resamplingRate: ResamplingRate = ResamplingRate.NATIVE_DIRECT,
    val replayGain: Boolean = true,
    val gaplessPlayback: Boolean = true
)

data class EqSettings(
    val isBypassed: Boolean = false, // Master Pure Direct Bypass
    val activePreset: String = "Warm Acoustic",
    // 10 bands: 32Hz, 64Hz, 125Hz, 250Hz, 500Hz, 1kHz, 2kHz, 4kHz, 8kHz, 16kHz (-12.0 to +12.0 dB)
    val bandLevels: List<Float> = listOf(0.5f, 1.2f, 2.5f, 1.8f, 0.4f, -0.6f, 0.8f, 2.2f, 3.4f, 1.5f)
)

data class PlaybackState(
    val currentTrack: Track? = null,
    val isPlaying: Boolean = false,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val isShuffle: Boolean = false,
    val repeatMode: Int = 0, // 0: off, 1: all, 2: one
    val playbackSpeed: Float = 1.0f, // 0.5x .. 2.0x
    val queue: List<Track> = emptyList(),
    val queueIndex: Int = 0,
    val isBitPerfectActive: Boolean = false,
    val sleepTimerRemainingSeconds: Int = 0 // 0 means inactive
)
