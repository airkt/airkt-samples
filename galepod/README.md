# Galepod

Galepod is a podcast app for Android: find podcasts by category, follow them, search, and listen with a queue, a sleep timer and a speed for each podcast. It is derived from Google's [Jetcaster](https://github.com/android/compose-samples) sample, with a new design in a dark and a light theme.

Its package is `dev.lscythe.samples.galepod`.

| Discover | Player | Library | Playback speed |
| --- | --- | --- | --- |
| <img src="assets/discover.png" width="200" alt="Discover screen with topics, podcast covers and the latest episodes"> | <img src="assets/player.png" width="200" alt="Player with a striped progress bar at 35 minutes of 52 and the playback controls"> | <img src="assets/library.png" width="200" alt="Library screen with followed podcasts and their latest episodes"> | <img src="assets/playback-speed.png" width="200" alt="Playback speed set to 1.25x for one podcast, with Skip silence turned on"> |

The podcasts in the pictures are invented sample data.

## Build

You need [mise](https://mise.jdx.dev), which installs JDK 21, and the Android SDK. To install the debug build on a connected device, run this in this folder:

```sh
mise exec -- ./gradlew :mobile:installDebug
```

To run a debug build on invented podcasts, no network needed, add `-Pgalepod.sampleData=true`. It fills in followed podcasts, positions and the queue only when the app has no data yet, so clear the app's data first if it was installed before.

## Checks

```sh
mise run galepod:verify
```

## Release signing

Create `keystore.properties` in this folder. Git ignores it, and it must never be committed:

```properties
storeFile=path/to/release.keystore
storePassword=...
keyAlias=...
keyPassword=...
```

Or set `GALEPOD_KEYSTORE_PATH`, `GALEPOD_KEYSTORE_PASSWORD`, `GALEPOD_KEY_ALIAS` and `GALEPOD_KEY_PASSWORD` in the environment.

Then run `mise run galepod:release`. Without a key the release is unsigned. How GitHub builds a release is in the [repository README](../README.md#releases).

## Modules

- `mobile`: the activity, screens, navigation and the Media3 playback service.
- `core/designsystem`: colors, type, shapes and shared components.
- `core/data`: the podcast feeds, the RSS fetcher, the Room database and the repositories.
- `core/domain`: use cases, the `EpisodePlayer` contract and the models the screens show.
- `core/data-testing`, `core/domain-testing`: test doubles and preview data.

## Licence

Apache License 2.0, see [LICENSE](LICENSE). Galepod keeps the copyright notices of Jetcaster, Copyright The Android Open Source Project, and marks the files it changed. The fonts are under the SIL Open Font License, see [ASSETS_LICENSE](ASSETS_LICENSE).
