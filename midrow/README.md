# Midrow

Midrow is a movie and TV show app for Android: browse what is coming up and what is popular, search, read the details and keep a wishlist. It is derived from [Cinemax](https://github.com/AfigAliyev/Cinemax) by Afig Aliyev, with a new design in a dark and a light theme.

This product uses the TMDB API but is not endorsed or certified by TMDB.

| Home | Details | Search | Wishlist |
| --- | --- | --- | --- |
| <img src="assets/home.png" alt="Midrow's home page with upcoming movies" width="200"> | <img src="assets/details.png" alt="The details of a movie, with a button to add it to the wishlist" width="200"> | <img src="assets/search.png" alt="The search page with movies to discover" width="200"> | <img src="assets/wishlist.png" alt="The wishlist with three saved movies" width="200"> |

The movies in the pictures are invented sample data.

## Build

You need [mise](https://mise.jdx.dev), which installs JDK 21, and the Android SDK.

1. Create a v3 API key at [The Movie Database](https://www.themoviedb.org/settings/api).
2. Put it in `local.properties` in this folder, or in the `MIDROW_TMDB_API_KEY` environment variable:

   ```properties
   midrow.tmdb.apikey=YOUR_KEY
   ```

3. Run `mise run midrow:install`.

Without a key the project still builds and its checks still run, but the debug app cannot load movies and a release build stops with an error.

To run a debug build on invented titles instead of TMDB, no key needed, add `-Pmidrow.sampleData=true`.

## Checks

```sh
mise run midrow:verify
```

## Release signing

Create `keystore.properties` in this folder. Git ignores it, and it must never be committed:

```properties
storeFile=path/to/release.keystore
storePassword=...
keyAlias=...
keyPassword=...
```

Or set `MIDROW_KEYSTORE_PATH`, `MIDROW_KEYSTORE_PASSWORD`, `MIDROW_KEY_ALIAS` and `MIDROW_KEY_PASSWORD` in the environment.

Then run `mise run midrow:release`. Without a key the release is unsigned. How GitHub builds a release is in the [repository README](../README.md#releases).

## Modules

- `app`: the activity, navigation host and app-wide wiring.
- `features/*`: one module per screen: home, list, details, search, wishlist and settings.
- `core/core-designsystem`: colors, type, shapes and basic components.
- `core/core-ui`: components, icons and text shared by the screens.
- `core/core-domain`, `core/core-model`: use cases and the models the screens show.
- `core/core-data`, `core/core-network`, `core/core-database`: repositories, the TMDB client and the Room database.
- `core/core-common`, `core/core-navigation`: shared helpers and navigation types.
- `benchmark`: startup benchmark and baseline profile generator.
- `build-logic`: Gradle convention plugins.

## Baseline profile

Run `BaselineProfileGenerator` from `benchmark` on an AOSP emulator, then copy the result to `app/src/main/baseline-prof.txt`.

## Licence

Apache License 2.0, see [LICENSE](LICENSE). Midrow keeps the copyright notices of Cinemax, Copyright 2022 Afig Aliyev, and marks the files it changed. The fonts are under the SIL Open Font License, see [ASSETS_LICENSE](ASSETS_LICENSE).
