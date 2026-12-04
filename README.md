<div align="center">

<img src="docs/assets/aether-banner.svg" alt="Aether Audio Banner" width="100%"/>

<br/><br/>

[![Android](https://img.shields.io/badge/Android-API%2026--34-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-2024.10.01-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Media3](https://img.shields.io/badge/Jetpack%20Media3-1.4.1-E5A95D?style=for-the-badge)](https://developer.android.com/media/media3)
[![Offline](https://img.shields.io/badge/100%25%20Offline-Zero%20Trackers-00C853?style=for-the-badge&logo=shield&logoColor=white)](#-strict-privacy--offline-guarantee)
[![License: MIT](https://img.shields.io/badge/License-MIT-82B8E6?style=for-the-badge)](LICENSE)

<h3>
  Precision, without compromise.<br/>
  <sub>A 100% offline, zero-ad, zero-tracker audiophile MP3/FLAC music player for Android with an iOS-inspired Liquid Glass dark UI.</sub>
</h3>

[Features](#-core-features) • [Screenshots](#-interface-showcase) • [Privacy Audit](#-strict-privacy--offline-guarantee) • [Architecture](#-architecture) • [Build Setup](#-quick-start--build)

</div>

---

## ✨ Interface Showcase

<div align="center">

| Now Playing | Library | Audio Engine & Theme |
| :---: | :---: | :---: |
| <img src="docs/screenshots/now-playing.png" width="260" alt="Now Playing Screen"/> | <img src="docs/screenshots/library.png" width="260" alt="Library Screen"/> | <img src="docs/screenshots/audio-engine.png" width="260" alt="Audio Engine Screen"/> |
| *Interactive Waveform Seekbar, Dynamic Palette Glow, Speed Control & Specs Badge* | *Inline Offline Search, Filter Chips, Folder Carousel, Album Grid & Mini-Player* | *Bit-Perfect USB DAC Pipeline, Smooth 10-Band Bezier EQ & Live Theme Engine* |

</div>

---

## 🎧 Core Features

### 🔊 Audiophile Audio Engine (`PlaybackService` & `AudioEngineController`)
- **32-Bit Float PCM Pipeline:** Powered by Jetpack Media3 (`ExoPlayer` + `DefaultAudioSink`) with `setEnableFloatOutput(true)`, gapless playback, audio focus management (`USAGE_MEDIA` / `AUDIO_CONTENT_TYPE_MUSIC`), and noisy-audio pause handling.
- **Bit-Perfect USB DAC Mode (Android 14+ / API 34+):** Detects external USB DACs via `AudioDeviceCallback`, inspects `AudioManager.getSupportedMixerAttributes()`, and activates `AudioMixerAttributes.MIXER_BEHAVIOR_BIT_PERFECT` with graceful fallback on older Android versions.
- **Smooth 10-Band Equalizer & Pure Direct Bypass:** Powered by `DynamicsProcessing` on Android 9+ (API 28+) with `Equalizer` fallback on API 26–27. Features an interactive Cubic Bezier curve (`32Hz` to `16kHz`, `±12 dB`) with decoupled zero-lag drag tracking, magnetic `0.0 dB` snap, floating frequency/dB readout badge, haptic feedback, presets (`Audiophile Flat`, `Warm Acoustic`, `Studio Reference`, `Bass Precision`, `Custom`), and a master **Pure Direct Bypass** switch.
- **Playback Speed Control (`0.50×` – `2.00×`):** Dedicated Liquid Glass speed sheet (`SpeedControlSheet`) with quick segmented pills (`0.5×`, `0.75×`, `1.0×`, `1.25×`, `1.5×`, `2.0×`), fine `0.05×` step slider, pitch preservation, and live speed pill badge on Now Playing & Mini-Player.
- **Resampling & ReplayGain:** Selectable resampling targets (`Native Direct`, `96 kHz`, `192 kHz`), EBU R128 ReplayGain toggle, and Gapless Playback control persisted via Preferences DataStore.

### 📂 Local Library, Search & Extras
- **Multi-Format Scanner (`AudioScanner`):** Queries `MediaStore.Audio.Media` for `FLAC`, `WAV`, `MP3`, `M4A`, `OGG`, and `OPUS` files, extracting bit depth (`16`/`24`/`32-bit`), sample rate (`44.1`/`96`/`192 kHz`), and bitrate into a local Room database.
- **Instant Home & Spotlight Search:** Interactive search bar directly on the Library home screen with live **Matching Tracks** results, plus an auto-focused `SearchScreen` tab, active filter chips (`All`, `Folders`, `Albums`, `Artists`, `Hi-Res`), and sort modes (`A–Z`, `Tracks`, `Hi-Res`).
- **Noise & Folder Filtering:** Automatically skips WhatsApp voice notes / cache directories and supports custom folder exclusion (`ExcludedFolderEntity`).
- **Synced `.lrc` Lyrics:** Automatically discovers `.lrc` files matching track filenames via `LrcParser` with tap-to-seek synchronized lyrics modal (`LyricsDialog`).
- **`.m3u` Playlists, Sleep Timer & Queue:** Import/export `.m3u` playlists (`M3uHelper`), smooth sleep timer countdown (`SleepTimerDialog`), and interactive queue drawer (`QueueBottomSheet`).

### 🪟 iPhone-Inspired "Liquid Glass" Dark UI & Navigation
- **Frosted Specular Glass Surfaces:** Translucent dark glass (`#14181E`), top-lit specular borders, spring-press card animations, haptic feedback, floating capsule bottom navigation bar, and inset-safe gesture padding.
- **Real Album Artwork & Dynamic Glow:** Loads embedded/MediaStore artwork via Coil (`AlbumArtwork`) and extracts dominant vibrant colors with `androidx.palette` for the Now Playing radial ambient glow.
- **Live Persisted Themes & Layouts:** Visual modes (`AMOLED Black`, `Dynamic Album Art`, `Nordic Frost`, `Sepia Studio`), Now Playing layouts (`Immersive`, `Waveform Minimalist`, `Classic Vinyl` with rotating vinyl animation), and live app-wide typography (`Inter`, `System Sans`, `Roboto Mono`).
- **Stack-Aware Back Navigation:** `BackHandler` in `MainActivity` cleanly dismisses open modals, clears active search queries, and pops screen history with iOS-style horizontal slide transitions.

---

## 🔒 Strict Privacy & Offline Guarantee

**Aether Audio** is **provably offline** at the Android OS level. `app/src/main/AndroidManifest.xml` explicitly removes network permissions with `tools:node="remove"` so even transitive dependencies cannot declare them:

```xml
<uses-permission android:name="android.permission.INTERNET" tools:node="remove" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" tools:node="remove" />
```

Verified directly on the compiled APK via `aapt dump permissions`:

```text
package: com.aetheraudio.player
uses-permission: name='android.permission.READ_MEDIA_AUDIO'
uses-permission: name='android.permission.READ_EXTERNAL_STORAGE' maxSdkVersion='32'
uses-permission: name='android.permission.FOREGROUND_SERVICE'
uses-permission: name='android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK'
uses-permission: name='android.permission.POST_NOTIFICATIONS'
```

- ✅ **Zero** Firebase, Crashlytics, or Google Play Services
- ✅ **Zero** ads, analytics, or crash uploaders
- ✅ Automated CI check verifies zero network permissions on every push

---

## 🏗️ Architecture

```mermaid
flowchart LR
    UI["Jetpack Compose UI\n(NowPlaying • Library • AudioEngine • SpeedSheet)"] --> VM["PlayerViewModel\n(StateFlow & Coroutines)"]
    VM --> DB["Room Database\n(TrackDao • ExcludedFolders)"]
    VM --> DS["Preferences DataStore\n(ThemeSettings • EqSettings)"]
    VM --> SVC["PlaybackService\n(MediaSessionService + ExoPlayer)"]
    SVC --> DSP["AudioEngineController\n(USB DAC Bit-Perfect + DynamicsProcessing 10-Band EQ)"]
    SCAN["AudioScanner\n(MediaStore + LrcParser + M3uHelper)"] --> DB
```

### Project Structure

```text
AetherAudio/
├── .env                                 # Local environment & build defaults
├── .env.example                         # Environment template for .env.local overrides
├── .github/workflows/android-ci.yml     # CI build & offline manifest audit
├── app/
│   ├── build.gradle.kts                 # Dependencies & Android SDK configuration
│   ├── proguard-rules.pro               # R8/ProGuard rules
│   └── src/main/
│       ├── AndroidManifest.xml          # Minimal local permissions + network removal
│       └── java/com/aetheraudio/player/
│           ├── AetherApp.kt
│           ├── MainActivity.kt          # BackHandler stack nav + iOS AnimatedContent
│           ├── audio/AudioEngineController.kt
│           ├── data/
│           │   ├── local/               # AetherDatabase, TrackDao, PreferencesRepository
│           │   └── scanner/             # AudioScanner, LrcParser, M3uHelper
│           ├── model/                   # Track, AudioModels
│           ├── service/PlaybackService.kt
│           └── ui/
│               ├── components/          # LiquidGlass, AlbumArtwork, WaveformSeekBar, EqCurveVisualizer, MiniPlayer
│               ├── screens/             # NowPlaying, Library, AudioEngine, Folders, Search, SpeedControlSheet, Modals
│               ├── theme/               # Color, Theme (Typography & VisualMode)
│               └── viewmodel/PlayerViewModel.kt
└── docs/
    ├── assets/aether-banner.svg
    └── screenshots/
```

---

## 🛠️ Tech Stack

| Layer | Technology | Version |
| :--- | :--- | :--- |
| **Language** | Kotlin | `2.0.21` |
| **UI Toolkit** | Jetpack Compose + Material 3 | BOM `2024.10.01` |
| **Audio Playback** | Jetpack Media3 (`ExoPlayer`, `MediaSessionService`) | `1.4.1` |
| **DSP & Hardware** | `DynamicsProcessing` (API 28+) / `AudioMixerAttributes` (API 34+) | Android SDK 34 |
| **Persistence** | Room (`ksp`) + Preferences DataStore | `2.6.1` / `1.1.1` |
| **Media & Imaging** | Coil Compose + AndroidX Palette | `2.7.0` / `1.0.0` |
| **Build System** | Android Gradle Plugin + Gradle | `8.5.2` / `8.10.2` |

---

## 🚀 Quick Start & Build

### Prerequisites
- **JDK 17** (Eclipse Temurin / OpenJDK 17)
- **Android SDK** (`compileSdk 34`, `build-tools 34.0.0`)

### 1. Clone the Repository
```bash
git clone https://github.com/Amman-stack/AetherAudio.git
cd AetherAudio
```

### 2. Configure Environment (`.env` & `local.properties`)
The repository includes `.env` (safe defaults) and `.env.example`. For machine-specific overrides or release signing keys, copy `.env.example` to `.env.local` (gitignored):
```bash
cp .env.example .env.local
```
Ensure `local.properties` points to your Android SDK:
```properties
sdk.dir=/path/to/your/Android/Sdk
```

### 3. Build Debug APK
```bash
./gradlew assembleDebug
```
The compiled APK will be output to:
```text
app/build/outputs/apk/debug/app-debug.apk
```

---

## 📄 Documentation & Policies

- [CHANGELOG.md](CHANGELOG.md) — Release history
- [CONTRIBUTING.md](CONTRIBUTING.md) — Contribution guidelines
- [SECURITY.md](SECURITY.md) — Offline privacy verification policy
- [LICENSE](LICENSE) — MIT License

<div align="center">
  <sub>Built with focus on pure offline audio fidelity • Copyright © 2026 Amman-stack</sub>
</div>
