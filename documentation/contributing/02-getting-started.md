# Getting Started

> How to clone, configure and run native MiTeVe-APK for the first time.

---

## Clone the repository

```bash
git clone https://github.com/sh4dow18/miteve-apk.git
cd miteve-apk
git checkout develop
```

---

## Open in Android Studio

1. Open Android Studio → **Open** → `miteve-apk` folder.
2. Let Gradle sync (AGP 8.9.1, `compileSdk 36`).
3. Verify that the modules and launchers exist:
   - `MobileActivity` (phone launcher: `LAUNCHER`, no `LEANBACK_LAUNCHER`)
   - `TvActivity` (TV launcher: `LEANBACK_LAUNCHER` + `android:banner`)

---

## dev / prod flavors

The project uses two flavors (see `app/build.gradle.kts`):

| Flavor | `applicationIdSuffix` | `BuildConfig.API_HOST` | Usage |
| ------ | --------------------- | ---------------------- | ----- |
| `dev` | `.dev` (debug builds add `.debug` → `app.miteve.dev.debug`) | `https://dev-api.miteve.vercel.app` (overridable via `api.host.dev` in `local.properties`) | Daily development, QA |
| `prod` | (none) | `https://miteve.ddnsfree.com/new-api` | Release / Play Store |

Commands:

```bash
# Build dev variant (the everyday one)
./gradlew app:assembleDevDebug

# Install on phone emulator
./gradlew app:installDevDebug

# Build prod release (signed, see keystore below)
./gradlew app:assembleProdRelease
./gradlew app:bundleProdRelease
```

> All examples in this guide use `devDebug` unless stated otherwise.

---

## `local.properties` and keystore (fix)

**Never commit `local.properties` or the keystore.** If the release fails with
`Keystore file not set` or `signingConfig`, apply this fix:

```properties
# local.properties (DO NOT commit)
sdk.dir=C\:\\Users\\tu-usuario\\AppData\\Local\\Android\\Sdk
store.file=C\:/Users/tu-usuario/keystores/miteve-release.jks
store.password=****
key.alias=miteve
key.password=****
```

1. Create the keystore only once:
   ```bash
   keytool -genkeypair -v -keystore miteve-release.jks -alias miteve -keyalg RSA -keysize 2048 -validity 10000
   ```
2. Store it **outside the repo** and point `store.file` to that path.
3. `app/build.gradle.kts` applies the release signing config to the whole `release` build type (`prodRelease` and `devRelease`), falling back to the debug key when `store.file` is blank; `devDebug` signs with the automatic debug key.

See [Releases](11-releases.md) for the full Play Store flow.

---

## Run phone + TV

1. Start the **phone** emulator → Run `app` (`devDebug` variant) → opens `MobileActivity`.
2. Start the **TV** emulator → Run `app` (`devDebug` variant) → opens `TvActivity` (Leanback).
3. Test login against the `dev` backend and navigate with touch (phone) and D-pad (TV).

---

## Verify it works

1. The app opens without crashing on both emulators.
2. The player plays with Media3/ExoPlayer (see `player-offline`).
3. No errors in Logcat (tags `MiteveCrash` and `PlayerSubs`).
4. `./gradlew app:assembleDevDebug` finishes green.
