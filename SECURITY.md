# Security & Offline Privacy Policy

## Provably Offline Guarantee

**Aether Audio** (`com.aetheraudio.player`) is engineered from the ground up to be **100% offline** at the Android OS permission level.

### Permission Boundaries
`AndroidManifest.xml` explicitly enforces removal of network permissions via `tools:node="remove"`:
- `android.permission.INTERNET` — **Removed**
- `android.permission.ACCESS_NETWORK_STATE` — **Removed**

Only minimal local media and playback permissions are declared:
- `READ_MEDIA_AUDIO` (Android 13+ / API 33+)
- `READ_EXTERNAL_STORAGE` (`maxSdkVersion="32"`)
- `FOREGROUND_SERVICE`
- `FOREGROUND_SERVICE_MEDIA_PLAYBACK`
- `POST_NOTIFICATIONS` (Media playback notification controls)

### Zero Telemetry & Zero Third-Party Trackers
- No Firebase, Crashlytics, Google Play Services, or analytics SDKs.
- No crash reporting uploads, device fingerprinting, or advertising frameworks.

## Reporting a Vulnerability

If you discover a security or privacy regression (such as a transitive dependency attempting to inject `INTERNET` or `ACCESS_NETWORK_STATE`), please open an issue or contact the maintainer directly. Pull requests that introduce any network permission will be rejected automatically by CI.
