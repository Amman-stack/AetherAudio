# Contributing to Aether Audio

Thank you for your interest in contributing to **Aether Audio**!

## Core Principles
1. **Strict Offline Privacy:** Never introduce `INTERNET`, `ACCESS_NETWORK_STATE`, analytics, telemetry, or remote SDK dependencies.
2. **Audiophile Fidelity:** Preserve 32-bit float PCM output, gapless transitions, and Bit-Perfect USB DAC routing paths.
3. **Liquid Glass Design:** Follow the dark-mode-first translucent glass aesthetic (`Color(0xCC14181E)` surfaces, `1.dp` subtle borders, warm amber `#E5A95D` & ice blue `#82B8E6` accents).

## Development Workflow
1. Fork the repository and create a feature branch:
   ```bash
   git checkout -b feat/your-feature-name
   ```
2. Copy `.env.example` to `.env.local` if you need custom local paths or signing settings.
3. Make your changes using clean Kotlin & Jetpack Compose idioms.
4. Verify the debug build compiles cleanly:
   ```bash
   ./gradlew assembleDebug
   ```
5. Open a Pull Request using the PR template and ensure all CI checks pass.
