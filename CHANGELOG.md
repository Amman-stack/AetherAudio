# Changelog

All notable changes to **Aether Audio** will be documented in this file.

## [1.0.0] - 2026-12-01

### Added
- **Offline Audio Engine:** `PlaybackService` (`MediaSessionService`) powered by Jetpack Media3 (`1.4.1`) with 32-bit float PCM output (`DefaultAudioSink`), gapless playback, audio focus handling, and noisy audio pause support.
- **Bit-Perfect USB DAC Mode:** Automatic external USB DAC detection via `AudioDeviceCallback` and `AudioMixerAttributes.MIXER_BEHAVIOR_BIT_PERFECT` routing on Android 14+ (API 34+) with graceful fallback.
- **10-Band EQ & Pure Direct Bypass:** Interactive Cubic Bezier curve visualizer over 10 target frequency bands (`32Hz`–`16kHz`), 4 audiophile presets + Custom, and master Pure Direct DSP bypass switch.
- **Local Library & Metadata Scanner:** `MediaStore` scanner for `FLAC`, `WAV`, `MP3`, `M4A`, `OGG`, and `OPUS` extracting bit depth, sample rate, bitrate, and folder paths into Room, with folder exclusion support.
- **Audiophile Extras:** `.lrc` synced lyrics parser & modal, `.m3u` playlist import/export helper, sleep timer, and interactive playback queue.
- **Liquid Glass Dark UI:** `NowPlayingScreen`, `LibraryScreen`, `AudioEngineScreen`, `FoldersScreen`, `SearchScreen`, and floating `MiniPlayer` with live persisted DataStore themes (`AMOLED Black`, `Dynamic Album Art`, `Nordic Frost`, `Sepia Studio`).
- **Provable Offline Security:** `AndroidManifest.xml` strips `INTERNET` and `ACCESS_NETWORK_STATE` permissions.
