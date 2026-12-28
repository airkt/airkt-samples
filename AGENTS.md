# airkt-samples

Sample Android apps for [Airkt](https://github.com/airkt/airkt). Each folder is its own Gradle build with its own wrapper: run `./gradlew` inside `galepod/` or `midrow/`, or a task from `mise.toml` anywhere. Work items are issues in [airkt-planning](https://github.com/airkt/airkt-planning).

## Checks and releases

- Check a change with `mise run galepod:verify` or `mise run midrow:verify`. CI runs the same tasks, only for the apps a pull request touches.
- release-please keeps one release pull request per app. It counts a commit for the app whose folder it touches, so keep a `feat` or `fix` inside one app folder.
- Never edit `appVersion`, a `CHANGELOG.md` or `.release-please-manifest.json` by hand. The version code comes from the version: 1.2.3 is 10203.
- Signing keys and the TMDB key for releases live only in the GitHub environments `galepod` and `midrow`. Pull request workflows get no secrets.

## Galepod

- Build, signing and module list: `galepod/README.md`.
- `-Pgalepod.sampleData=true` fills a debug build with invented podcasts, positions and a queue, for screenshots and work without a network. The data lives in `mobile/src/debug` and must never reach a release.
- Colors and type come from `GalepodTheme.colors` and `GalepodType`. Screens share their rows, buttons, sheets, dock and empty states through `mobile`'s `ui/shared`.
- Window width decides the layout: a floating dock and larger cards from 600 dp (`isWideWindow()`), the dock in one row from 700 dp, and the podcast in a second pane from 840 dp. Card sizes come from `PodcastCardSizes`, and episode lists use `EpisodeGrid` for one or two columns.
- The build collects the licenses that the app shows. Where a library's own data is wrong or missing, correct it in `mobile/aboutlibraries`. An entry there only adds licenses: to replace a wrong one, also exclude the library in `mobile/build.gradle.kts`, as JDOM does.
- A change to a Room entity needs a new database version, a migration and the exported schema in `core/data/schemas`. The database holds what people follow, so never fall back to a destructive migration.

## Midrow

- Build, key, signing and module list: `midrow/README.md`.
- `-Pmidrow.sampleData=true` fills a debug build with invented titles and drawn artwork, for screenshots and work without a TMDB key. The data lives in `app/src/debug` and must never reach a release.
- Colors, type and shapes come from `MidrowTheme`. Screens share their cards, headers, empty states and transitions through `core/core-ui`.
- Window size decides the layout: `currentWindowWidth()` returns `Compact`, `Medium` (from 600 dp) or `Expanded` (from 840 dp).
- TMDB leaves fields null or out. Parse only what the app shows, and make it nullable unless TMDB always sends it.

## Rules

- Never commit a TMDB key, a keystore, `local.properties` or `keystore.properties`.
- Ask before adding a permission, a network host or a library that collects data to either app: each one breaks its published privacy policy.
- A file that comes from Cinemax keeps its Afig Aliyev copyright header plus a line saying AirKt modified it. New files get the AirKt header.
- Tests use Kotest, and new code is Kotlin only. `midrow/benchmark` keeps its JUnit runner.
- Branches, commits and PR titles follow [CONTRIBUTING.md](https://github.com/airkt/.github/blob/main/CONTRIBUTING.md).
