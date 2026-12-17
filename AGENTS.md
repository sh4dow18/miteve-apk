# AGENTS.md — miteve-apk

Kotlin + Compose + Compose TV, single APK dual launcher (phone/TV). Flavors `dev`/`prod`, `compileSdk 36`, AGP 8.9.1, JDK 17.

## Commands

- Build dev (daily): `./gradlew app:assembleDevDebug` · install: `./gradlew app:installDevDebug`.
- Release: `./gradlew app:assembleProdRelease` / `./gradlew app:bundleProdRelease` (requires keystore in `local.properties`, never committed).
- Tests: `./gradlew app:connectedDevDebugAndroidTest` (instrumented; allow-failure in CI without emulator) · lint: `./gradlew app:lintDevDebug`.
- Quick check before committing: `assembleDevDebug` green + tested on phone and TV emulators.

## Wiring (read before changing)

- Launchers: `MobileActivity` (`LAUNCHER`, phone: touch/PiP) + `TvActivity` (`LEANBACK_LAUNCHER` + `android:banner`, TV: D-pad/focus/overscan). Both activities use ONE shared `MiteveNavGraph(navController, isTv, ...)`; twin Screens share `ViewModel` + `UiState` (e.g.: `PlayerMobileScreen`/`PlayerTvScreen` → `PlayerViewModel`/`PlayerUiState`).
- Network: Retrofit against `BuildConfig.API_HOST` (`dev` → `https://dev-api.miteve.vercel.app`, `prod` → `https://miteve.ddnsfree.com/new-api`); `STREAM_HOST` is `https://miteve.ddnsfree.com/stream`. Never hardcode hosts.
- Offline: Media3/ExoPlayer DASH + Room + WorkManager (Wi-Fi only via `NetworkType.UNMETERED`) via `domain` use cases (see `player-offline`, `room-sync`, `download-manager-ux`).
- Architecture: `presentation (Mobile + TV) → domain ← data`. UI only consumes `UiState`/`Intent`; no SQL or HTTP in `presentation`.
- Secrets: `local.properties` (sdk.dir + keystore) outside the repo (see `conn-secrets-android`).

## Conventions (enforced in review)

- `kotlin-format-android` (ktfmt) + `compose-structure` (route-state-viewmodel-content, `UiState`+`Intent`); theming `compose-theming` (Material3 dark `#141414`, centralized tokens); TV with `compose-tv-pattern` (visible focus, full D-pad, overscan).
- Mandatory parity: every phone Screen has a TV twin (or justification per `parity-phone-tv`); each PR includes a `Phone vs TV` section with screenshots + focus.
- Errors via `Result<T>` + `ErrorHandler` with Snackbar (`error-handling-android`); visible text localizable; code, commits and PRs (title + body) in English.

## Git guardrails (CI blocks on violation)

- Branch from `develop`: `Tipo/<issue>-short-description`, types `Feature|Fix|Refactor|Docs` (capitalized). Exempt: `main`, `develop`, `release/*`, `hotfix/*`.
- Commit: `#<issue> <type>: <desc>` in lowercase English, types `feat|fix|refactor|docs|style|test|chore`. The `#` must match the branch; `Docs/*` only accepts `docs:`.
- PR: title = exact branch name (`release/*`/`hotfix/*` PRs: `vX.Y.Z`); base `develop`; complete template + `Phone vs TV` (Mobile PASS + TV PASS with focus + command); body in English at process level (what process/product capability changes and how it is verified, not a code dump). Merges: `develop` 1 approval, `main`/`release/*` 2. Auto reviewer: `sh4dow18`.

## Do-not-touch rules

- Version only in `release/*`/`hotfix/*`: `versionCode` (+1 always) + `versionName` (`X.Y.Z`) in `app/build.gradle.kts`, in sync with miteve-web (`package.json`) and miteve-api. Tags/releases (`vX.Y.Z`) from the GitHub UI or `gh release create`, never local (`git tag`).
- Full contributor docs: `documentation/contributing/` (numbered guides) + `CONTRIBUTING.md`. Do not touch `.opencode/skills`.
