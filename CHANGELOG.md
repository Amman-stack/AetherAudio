# Changelog

All notable changes to **Aether Audio** will be documented in this file.

## [1.1.0] - 2026-12-04

### Added
- **Playback Speed Control (`0.50×` – `2.00×`):** Added `SpeedControlSheet` modal with quick preset pills (`0.5×`–`2.0×`), fine `0.05×` slider, live Now Playing & Mini-Player speed badge, and `ExoPlayer.setPlaybackSpeed` integration.
- **Working Inline Home Search & Filter Modes:** Made the Library search bar live-editable with instant **Matching Tracks** results, clear button, functional filter chips (`All`, `Folders`, `Albums`, `Artists`, `Hi-Res`), sort toggle (`A–Z`, `Tracks`, `Hi-Res`), and auto-focused `SearchScreen`.
- **Stack-Based Back Navigation:** Added `BackHandler` and navigation stack in `MainActivity` so system Back dismisses sheets/dialogs, clears search, and pops screens instead of closing the app.
- **Real Album Art & Dynamic Palette Glow:** Added `AlbumArtwork` using Coil + `androidx.palette` for dynamic glow extraction, `Classic Vinyl` rotation mode, and `Waveform Minimalist` layout support.

### Improved
- **Smooth 10-Band EQ:** Upgraded `AudioEngineController` to `DynamicsProcessing` (API 28+ 10-band pre-EQ with `Equalizer` fallback) and rebuilt `EqCurveVisualizer` with decoupled local gesture state, magnetic `0.0 dB` snap, floating dB readout badge, and haptic feedback.
- **iOS Liquid Glass UI Polish:** Added top-lit specular glass borders, spring press animations, floating capsule bottom navigation bar, live app-wide `Typography` switching, and edge-to-edge `navigationBarsPadding()`.

## [1.0.0] - 2026-12-01

### Added
- **Offline Audio Engine:** `PlaybackService` (`MediaSessionService`) powered by Jetpack Media3 (`1.4.1`) with 32-bit float PCM output (`DefaultAudioSink`), gapless playback, audio focus handling, and noisy audio pause support.
- **Bit-Perfect USB DAC Mode:** Automatic external USB DAC detection via `AudioDeviceCallback` and `AudioMixerAttributes.MIXER_BEHAVIOR_BIT_PERFECT` routing on Android 14+ (API 34+) with graceful fallback.
- **10-Band EQ & Pure Direct Bypass:** Interactive Cubic Bezier curve visualizer over 10 target frequency bands (`32Hz`–`16kHz`), 4 audiophile presets + Custom, and master Pure Direct DSP bypass switch.
- **Local Library & Metadata Scanner:** `MediaStore` scanner for `FLAC`, `WAV`, `MP3`, `M4A`, `OGG`, and `OPUS` extracting bit depth, sample rate, bitrate, and folder paths into Room, with folder exclusion support.
- **Audiophile Extras:** `.lrc` synced lyrics parser & modal, `.m3u` playlist import/export helper, sleep timer, and interactive playback queue.
- **Liquid Glass Dark UI:** `NowPlayingScreen`, `LibraryScreen`, `AudioEngineScreen`, `FoldersScreen`, `SearchScreen`, and floating `MiniPlayer` with live persisted DataStore themes (`AMOLED Black`, `Dynamic Album Art`, `Nordic Frost`, `Sepia Studio`).
- **Provable Offline Security:** `AndroidManifest.xml` strips `INTERNET` and `ACCESS_NETWORK_STATE` permissions.
