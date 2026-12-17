# Frequently Asked Questions

> Common problems and solutions in native MiTeVe-APK.

---

## Build and Gradle

### `assembleDevDebug` fails: "SDK location not found"

Create `local.properties` (do not commit) with:

```properties
sdk.dir=C\:\\Users\\tu-usuario\\AppData\\Local\\Android\\Sdk
```

### `Keystore file not set` on release

Add to `local.properties` `store.file/store.password/key.alias/key.password`
(see [Getting Started](02-getting-started.md)). `devDebug` does not need a keystore.

### Error: "compileSdk 36 not installed"

Install API 36 + build-tools 36.0.0 from SDK Manager (or let CI install it).

---

## Phone / TV emulators

### I don't see `TvActivity` in the phone emulator (or vice versa)

Expected: `MobileActivity` only appears in phone launchers, `TvActivity`
(only with `LEANBACK_LAUNCHER`) only on Android TV. Use the corresponding emulator.

### Focus is lost on TV

Verify: every TV screen must have an initial `focusRequester` and logical
D-pad focus order. Test up/down/left/right + OK + Back. See `compose-tv-pattern`.

### TV UI is cropped at the edges

Respect overscan (safe margins). Verify `android:banner` in `TvActivity`.

---

## Player and downloads

### ExoPlayer does not play offline

Verify: completed download in Room (`Download` with DONE status), file in
internal/app-specific storage, and network off. See `player-offline`.

### WorkManager downloads over mobile data

The code sets only `NetworkType.UNMETERED` (charging was deliberately removed,
see `DownloadRepositoryImpl.kt`). See `download-manager-ux`.

---

## Backend / Auth

### `401` against `BuildConfig.API_HOST`

Check flavor (`dev` → `https://dev-api.miteve.vercel.app`) and JWT refresh.
See `api-client-auth`. Never hardcode hosts: only `BuildConfig.API_HOST`.

---

## Git and PRs

### Commit rejected for format

Use `#<issue> <type>: <desc>` in English (e.g.: `#123 feat: add offline downloads`).
The `#` must match the branch. See [Commits](06-commits.md).

### PR without Phone vs TV section

Complete it with real phone + TV screenshots and the command
`./gradlew app:assembleDevDebug` green. See [Pull Requests](07-pull-requests.md).

### CI red on `connectedDevDebugAndroidTest`

That step is tolerant (`continue-on-error`): if there is no emulator in CI it warns
and does not block, but it must be recorded in the PR. The rest (assemble, lint,
commitlint, branch-lint) does block.

---

## Versions and releases

### Play rejects the AAB (`version code already used`)

Bump `versionCode` (+1) in `app/build.gradle.kts` and align `versionName` with web+api.
See [Versioning](10-versioning.md).

### Where does the TV banner go?

`android:banner` in `TvActivity` in `AndroidManifest.xml` + TV screenshots in the
Play listing. See [Releases](11-releases.md).

---

## Where to find help

| Resource | Where |
| -------- | ----- |
| Issues | https://github.com/sh4dow18/miteve-apk/issues |
| Guide | [CONTRIBUTING.md](../../CONTRIBUTING.md) |
| Board | Project `MiTeVe-APK` (Auto-add) |
| Android Docs | https://developer.android.com |
| Compose TV Docs | https://developer.android.com/tv/compose |
