# airkt-samples

Sample Android apps for [Airkt](https://github.com/airkt/airkt). Each folder is its own Gradle build with its own wrapper: run commands inside `aircast/` or `midrow/`. Work items are issues in [airkt-planning](https://github.com/airkt/airkt-planning).

## Midrow

- Build, key, signing and module list: `midrow/README.md`.
- Check a change with `./gradlew detekt spotlessCheck test :app:assembleDebug` (JDK 21).
- `-Pmidrow.sampleData=true` fills a debug build with invented titles and drawn artwork, for screenshots and work without a TMDB key. The data lives in `app/src/debug` and must never reach a release.
- Colors, type and shapes come from `MidrowTheme`. Screens share their cards, headers, empty states and transitions through `core/core-ui`.
- Window size decides the layout: `currentWindowWidth()` returns `Compact`, `Medium` (from 600 dp) or `Expanded` (from 840 dp).
- TMDB leaves fields null or out. Parse only what the app shows, and make it nullable unless TMDB always sends it.

## Rules

- Never commit a TMDB key, a keystore, `local.properties` or `keystore.properties`.
- Ask before adding a permission, a network host or a library that collects data to Midrow: each one breaks its published privacy policy.
- A file that comes from Cinemax keeps its Afig Aliyev copyright header plus a line saying AirKt modified it. New files get the AirKt header.
- Tests use Kotest, and new code is Kotlin only. `midrow/benchmark` keeps its JUnit runner.
- Branches, commits and PR titles follow [CONTRIBUTING.md](https://github.com/airkt/.github/blob/main/CONTRIBUTING.md).
