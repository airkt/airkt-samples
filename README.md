# Airkt samples

Sample Android apps that update screens over the air with [Airkt](https://github.com/airkt/airkt). Each sample lives in its own folder and builds on its own.

**Status:** early and private.

## Samples

| Sample | Screen | About |
| --- | --- | --- |
| [**Galepod**](galepod/) | <img src="galepod/assets/discover.png" width="200" alt="Galepod's Discover screen with topics, podcast covers and the latest episodes"> | Podcast app derived from Jetcaster ([android/compose-samples](https://github.com/android/compose-samples)), redesigned and adapted for [AirKt](https://github.com/airkt/airkt). |
| [**Midrow**](midrow/) | <img src="midrow/assets/home.png" width="200" alt="Midrow's home screen with coming and popular titles"> | Movie and TV show app derived from Cinemax ([AfigAliyev/Cinemax](https://github.com/AfigAliyev/Cinemax)), redesigned and adapted for [AirKt](https://github.com/airkt/airkt). |

## Checks

Install [mise](https://mise.jdx.dev) and the Android SDK, then run `mise run galepod:verify` or `mise run midrow:verify`. `mise tasks` lists the rest.

## Releases

Each app is released on its own, with tags such as `midrow-v1.0.0`:

1. release-please opens a release pull request for an app after a `feat` or `fix` in its folder reaches `main`.
2. Merging that pull request creates the tag and the GitHub Release.
3. The build waits for approval of the app's GitHub environment, `galepod` or `midrow`. Then it attaches the signed APK, the app bundle and `SHA256SUMS`.

If a build fails, use "Re-run failed jobs" on that run.

Each environment needs these secrets:

| Secret | Value |
| --- | --- |
| `KEYSTORE_BASE64` | The keystore file, encoded with `base64` |
| `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` | The keystore's password, key name and key password |
| `TMDB_API_KEY` | Midrow only: the TMDB key built into the app |

## Related repositories

- [airkt](https://github.com/airkt/airkt): the runtime, guest SDK and Gradle plugin the samples use.
- [airkt-planning](https://github.com/airkt/airkt-planning): issues and planning.

## Licence

Every sample in this repository is under the [Apache License 2.0](LICENSE). Galepod is based on Jetcaster from android/compose-samples, and Midrow is based on Cinemax by Afig Aliyev; see [NOTICE](NOTICE).
