# AirCast

AirCast (`dev.airkt.app.aircast`) is an Android podcast app built with Jetpack Compose and Material 3, derived from Google's [Jetcaster](https://github.com/android/compose-samples) sample and branded for [AirKt](https://github.com/airkt/airkt).

## Screenshots

| Home | Podcast Details | Player | Speed & Skip Silence | Search |
| :---: | :---: | :---: | :---: | :---: |
| <img src="./assets/home.png" width="180" alt="Home screen" /> | <img src="./assets/podcast-details.png" width="180" alt="Podcast details screen" /> | <img src="./assets/player.png" width="180" alt="Player screen" /> | <img src="./assets/speed-silence.png" width="180" alt="Speed and skip silence sheet" /> | <img src="./assets/search.png" width="180" alt="Search screen" /> |

## Features

- **Real audio playback** via Media3 ExoPlayer and `PlaybackService` (`MediaSessionService`) with background playback and media notification controls
- **Mini-Player & dual-origin transitions** animating from either the active Mini-Player bar or the tapped list item into the full-screen `PlayerScreen`
- **Non-blocking episode details** allowing preview of another episode without stopping active playback, plus a "Playing" shortcut pill and HTML show notes sheet
- **Continuous scrubber** showing active playback, buffered progress, and remaining duration
- **Per-episode resume progress & Played state** with progress bars, remaining time, automatic completion tracking, and manual Mark as played/unplayed
- **Persistent playback session & Up Next queue** surviving app restarts and force-stops
- **Per-podcast playback speed & Skip silence** (`ExoPlayer.skipSilenceEnabled`) plus sleep timer and episode sharing
- **Global search** across podcasts and episodes using Room queries with inline quick play
- **Offline-friendly browsing** with cached content, pull-to-refresh, and non-blocking error banner

## Modules

- `:mobile` — Android application, Compose UI, navigation, and Media3 playback service
- `:core:data` — Room database (`AirCastDatabase`), RSS fetcher, and repositories
- `:core:domain` — Use cases, `EpisodePlayer` contract, and `PlayerEpisode` models
- `:core:designsystem` — AirKt color palette, typography (`AirCastTypography`), shapes (`AirCastShapes`), and shared components
- `:core:data-testing` / `:core:domain-testing` — Test doubles and preview fixtures

## Build & Test

```bash
./gradlew :mobile:assembleDebug
./gradlew :mobile:assembleRelease
./gradlew testDebugUnitTest
```

## Release Signing

Release builds enable R8 minification and resource shrinking. Provide signing credentials via either `aircast/keystore.properties` (git-ignored) or environment variables:

- `keystore.properties` keys: `storeFile`, `storePassword`, `keyAlias`, `keyPassword`
- Environment variables: `AIRCAST_KEYSTORE_PATH`, `AIRCAST_KEYSTORE_PASSWORD`, `AIRCAST_KEY_ALIAS`, `AIRCAST_KEY_PASSWORD`

When neither is present, `:mobile:assembleRelease` produces an unsigned release APK.

## License

Licensed under the [Apache License, Version 2.0](LICENSE). Assets license details are in [ASSETS_LICENSE](ASSETS_LICENSE). Includes code derived from Jetcaster (`android/compose-samples`), Copyright The Android Open Source Project; see the repository [NOTICE](../NOTICE).
