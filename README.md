# MiTeVe APK

> **MiTeVe's native Android app** · *Single APK with dual launcher: phone (touch) + Android TV (D-pad)*
> Built with **Kotlin + Jetpack Compose + Compose TV**

<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-2.1.20-7F52FF?style=flat-square&logo=kotlin" alt="Kotlin"/>
  <img src="https://img.shields.io/badge/Jetpack-Compose-4285F4?style=flat-square&logo=jetpackcompose" alt="Compose"/>
  <img src="https://img.shields.io/badge/Android%20TV-Compose%20TV-3DDC84?style=flat-square&logo=android" alt="Compose TV"/>
  <img src="https://img.shields.io/badge/Media3-ExoPlayer-FF6D00?style=flat-square" alt="Media3"/>
  <img src="https://img.shields.io/badge/Hilt-DI-1E88E5?style=flat-square" alt="Hilt"/>
  <img src="https://img.shields.io/badge/Room-2.7.2-43A047?style=flat-square" alt="Room"/>
  <br/>
  <img src="https://img.shields.io/badge/Android-8.0%2B%20(minSdk%2026)-3DDC84?style=flat-square&logo=android" alt="minSdk 26"/>
  <img src="https://img.shields.io/badge/Version-1.0.0-blue?style=flat-square" alt="Version"/>
  <img src="https://img.shields.io/badge/Usage-Private-red?style=flat-square" alt="Private use"/>
</p>

<p align="center">
  <a href="#about">About</a> •
  <a href="#features">Features</a> •
  <a href="#tech-stack">Stack</a> •
  <a href="#architecture">Architecture</a> •
  <a href="#quick-start">Quick Start</a> •
  <a href="#documentation">Documentation</a>
</p>

---

## 📑 Table of Contents

- [About](#about)
- [Features](#features)
- [Tech Stack](#tech-stack)
- [Architecture](#architecture)
- [Project Structure](#project-structure)
- [Quick Start](#quick-start)
- [Configuration](#configuration)
- [Flavors and Environments](#flavors-and-environments)
- [Testing and CI](#testing-and-ci)
- [Documentation](#documentation)
- [How to Contribute](#how-to-contribute)
- [Ownership](#ownership)

---

<a id="about"></a>
## 📖 About

**MiTeVe APK** is the native Android client for the **MiTeVe** streaming platform: movies and series catalog, DASH player, offline downloads and user profiles. A single APK serves both phones and Android TV through two launchers that share ViewModels and state.

| Attribute | Detail |
|---|---|
| **Package** | `app.miteve` (debug: `.debug` · dev: `.dev`) |
| **Launchers** | `MobileActivity` (`LAUNCHER`, touch, PiP) · `TvActivity` (`LEANBACK_LAUNCHER` + `android:banner`, D-pad) |
| **Version** | `1.0.0` (versionCode `2`) |
| **SDKs** | compileSdk 36 · targetSdk 35 · minSdk 26 (Android 8.0+) |
| **Backend** | Own REST API (`BuildConfig.API_HOST`) + DASH streaming CDN (`BuildConfig.STREAM_HOST`) |
| **Deep links** | Custom scheme `miteve://` |

> **Why a native APK?** Better playback (Media3/ExoPlayer DASH), real offline downloads, native Android TV support with D-pad focus, PiP on phone and a Compose UI consistent with the web app.

---

<a id="features"></a>
## ✨ Features

| Module | Description |
|---|---|
| **Catalog** | Home, browse, movies, series, genres and content detail |
| **Player** | Media3/ExoPlayer with DASH; phone variant (touch, PiP) and TV variant (D-pad) |
| **Offline downloads** | WorkManager downloads with a foreground service, pause/cancel and a management screen |
| **Profiles** | Per-user profile selection and editing |
| **Account** | Login and registration with JWT |
| **Search** | Global movies/series search |
| **Admin** | Admin panel (role-gated) |
| **Support** | FAQ, bug reports and suggestions |
| **App / Update** | App info, update check and maintenance screen |
| **Offline / Not found** | Dedicated states (`OfflineScreen`, `NotFoundScreen`) |

**Cross-cutting capabilities:** 📱 Phone/TV parity (same `UiState` on both twins) · 🔐 JWT + roles · 🌐 Retrofit + OkHttp · 💾 Room + DataStore · ⬇️ WorkManager (Wi-Fi only) · 🖼️ Coil · 🔔 Download notifications · 📊 Optional Crashlytics/Analytics (runtime opt-in).

---

<a id="tech-stack"></a>
## 🧰 Tech Stack

| Layer | Technology | Purpose |
|---|---|---|
| **Language** | **Kotlin 2.1.20** · AGP 8.9.1 · Gradle 8.11.1 | Modern Android toolchain |
| **UI** | **Jetpack Compose** (BOM 2025.04.00) · **Compose TV 1.0.0** · Material 3 | Declarative phone + TV UI |
| **Architecture** | MVVM + `UiState`/`Intent` · Navigation Compose · Hilt 2.55 | Unidirectional state, DI |
| **Network** | **Retrofit 2.11** · OkHttp 4.12 · Gson | REST API consumption |
| **Playback** | **Media3/ExoPlayer 1.5.1** (DASH + UI) | Streaming player |
| **Data** | **Room 2.7.2** · DataStore Preferences 1.1.1 | Offline cache, preferences, session |
| **Background** | **WorkManager 2.8.1** + Hilt Work | Downloads and sync |
| **Images** | Coil 2.6.0 | Poster loading |
| **Crash / Analytics** | Firebase Crashlytics + Analytics (BOM 34.0.0) | Only if `google-services.json` exists and the user opts in |
| **Tests** | JUnit4 · Turbine · Robolectric · Compose UI Test | Unit and instrumented |

> Full dependency catalog: [`gradle/libs.versions.toml`](gradle/libs.versions.toml) · see [`documentation/contributing/17-packages.md`](documentation/contributing/17-packages.md).

---

<a id="architecture"></a>
## 🏗️ Architecture

Pragmatic Clean Architecture in three layers, with phone/TV parity in the presentation layer.

```text
presentation (Mobile + TV) ──▶ domain ◀── data
```

| Layer | Contents | Responsibility |
|---|---|---|
| `presentation/` | `MobileActivity`, `TvActivity`, nav graph, phone/TV Screens, ViewModels | Phone + TV UI, `UiState`/`Intent` |
| `domain/` | Use cases, models, repository interfaces, session | Android-free business logic |
| `data/` | Retrofit, Room, DataStore, Media3, WorkManager, repositories | Network, offline cache, downloads |

**Dependency rule:** `presentation → domain ← data`. The UI never talks to network/DB directly: everything goes through use cases + repositories.

**Mandatory parity:** every phone Screen has its TV twin (`HomeScreen`/`HomeTvScreen`) sharing `ViewModel` + `UiState`; only the presentation layer changes (touch vs D-pad/focus).

---

<a id="project-structure"></a>
## 📁 Project Structure

```text
miteve-apk/
├── app/
│   ├── build.gradle.kts          # SDKs, flavors, signing, BuildConfig (API_HOST…)
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml            # MobileActivity + TvActivity, miteve:// deep link
│       │   ├── kotlin/app/miteve/
│       │   │   ├── MiteveApp.kt              # Application (@HiltAndroidApp …)
│       │   │   ├── core/                    # analytics · auth · device · error · network · result · ui
│       │   │   ├── data/                    # api · datasource · db · download · mapper · repository · session · store · work
│       │   │   ├── di/                      # Hilt modules
│       │   │   ├── domain/                  # auth · model · repository · session · usecase
│       │   │   └── presentation/            # components · feature · navigation · session · startup
│       │   │       ├── MobileActivity.kt
│       │   │       ├── TvActivity.kt
│       │   │       └── feature/             # 22 features with phone/TV twins
│       │   └── res/                         # drawables, mipmap, xml (backup, network security…)
│       ├── test/                            # Unit tests (JUnit4, Robolectric)
│       └── androidTest/                     # Compose UI Test (phone + TV)
├── gradle/
│   ├── libs.versions.toml        # Version catalog
│   └── wrapper/                 # Gradle 8.11.1
├── documentation/contributing/  # 22 team guides
├── .github/                     # workflows (ci, commitlint, branch-lint, auto-assign) + templates
├── AGENTS.md                    # Rules for AI agents
└── CONTRIBUTING.md              # Root contribution guide
```

**Two launchers, one APK:**

| Launcher | Manifest | UX |
|---|---|---|
| `MobileActivity` | `LAUNCHER` · PiP · portrait | Touch, downloads, notifications |
| `TvActivity` | `LEANBACK_LAUNCHER` + `android:banner` | D-pad, visible focus, overscan |

---

<a id="quick-start"></a>
## 🚀 Quick Start

### Prerequisites

| Tool | Minimum | Notes |
|---|---|---|
| **JDK** | **17** | Required by AGP 8.9.1 |
| **Android Studio** | Latest stable | Main IDE |
| **Android SDK** | API 36 + build-tools 36.0.0 | `compileSdk 36` |
| **Git** | Latest | — |
| **OS** | Windows / macOS / Linux | Windows is the team's current environment |

Optional: Android TV 1080p emulator, physical TV device, Figma, opencode (AI agent).

### 1) Clone

```bash
git clone https://github.com/sh4dow18/miteve-apk.git
cd miteve-apk
git checkout develop
```

### 2) Configure `local.properties`

At the repo root (never committed):

```properties
sdk.dir=C\:\\Users\\YOUR_USER\\AppData\\Local\\Android\\Sdk

# Release signing (optional during development)
store.file=keystore/release.jks
store.password=your_password
key.alias=your_alias
key.password=your_key_password

# Local host overrides (optional)
api.host.dev=<DEV_API_HOST>
stream.host.dev=<STREAM_HOST>

# TMDB (optional)
tmdb.api.key=your_api_key
```

Without a keystore the `release` build signs with the debug key (with a warning). See [Connection strings](documentation/contributing/12-connection-strings.md) and [Certificates](documentation/contributing/16-certificates.md).

### 3) Build and run

```bash
./gradlew app:assembleDevDebug    # daily build
./gradlew app:installDevDebug     # install on emulator/device
```

Verify on **both** emulators (phone and TV) before opening a PR.

### Troubleshooting

| Symptom | Fix |
|---|---|
| `compileSdk 36 not installed` | Install API 36 + build-tools 36.0.0 in SDK Manager |
| Release signing fails | Check `store.file`/passwords in `local.properties` |
| Player won't play on real hardware | Don't use `10.0.2.2` as host; use the public default |
| Crashlytics not reporting | Missing `app/google-services.json` or the user didn't opt in |
| Instrumented tests fail | Make sure a phone/TV emulator is running |

More in the [FAQ](documentation/contributing/21-faq.md).

---

<a id="configuration"></a>
## ⚙️ Configuration

| File | Scope | Purpose |
|---|---|---|
| `local.properties` | **Local (ignored)** | SDK, keystore, dev hosts, TMDB key |
| `app/google-services.json` | **Local (ignored)** | Firebase/Crashlytics: if absent the build stays green and crash reporting falls back to Logcat |
| `app/build.gradle.kts` | **Project** | `buildConfigField`s, flavors, signing |
| Flavor `dev` | **Build** | `API_HOST` from local override or the dev default · `STREAM_HOST` from local override or the stream default |
| Flavor `prod` | **Build** | `API_HOST` and `STREAM_HOST` production defaults |

> Host values live in `app/build.gradle.kts` (and can be overridden in `local.properties`); they are not duplicated here on purpose since they may change.

---

<a id="flavors-and-environments"></a>
## 🌿 Flavors and Environments

| Flavor | applicationId | API_HOST | Use |
|---|---|---|---|
| `dev` | `app.miteve.dev` | Dev default, overridable via `api.host.dev` | Daily development, QA |
| `prod` | `app.miteve` | Production default | Release / Play Store |

Release commands (require keystore):

```bash
./gradlew app:assembleProdRelease
./gradlew app:bundleProdRelease
```

---

<a id="testing-and-ci"></a>
## 🧪 Testing and CI

```bash
./gradlew test                   # unit tests (JUnit4 + Turbine + Robolectric)
./gradlew app:connectedDevDebugAndroidTest   # instrumented (phone + TV)
./gradlew app:lintDevDebug       # lint
```

**CI** (`.github/workflows/ci.yml`, on push/PR to `develop`/`main`): JDK 17 + SDK 36 → `assembleDevDebug` → instrumented tests (allow-failure without emulator) → `lintDevDebug`. Additionally `commitlint.yml` and `branch-lint.yml` validate commit messages and branch names.

See [`apk-testing`](documentation/contributing/22-learn-more.md) and [07-pull-requests](documentation/contributing/07-pull-requests.md) for the phone/TV evidence matrix.

---

<a id="documentation"></a>
## 📚 Documentation

Guides in [`documentation/contributing/`](documentation/contributing/) (22 files):

| # | Guide | # | Guide |
|---|---|---|---|
| 1 | [Requirements](documentation/contributing/01-requirements.md) | 12 | [Connection Strings](documentation/contributing/12-connection-strings.md) |
| 2 | [Getting Started](documentation/contributing/02-getting-started.md) | 13 | [Database Backup](documentation/contributing/13-database-backup.md) |
| 3 | [Team](documentation/contributing/03-team.md) | 14 | [Database Migrations](documentation/contributing/14-database-migrations.md) |
| 4 | [Workflow](documentation/contributing/04-workflow.md) | 15 | [Deployments](documentation/contributing/15-deployments.md) |
| 5 | [Branching Strategy](documentation/contributing/05-branching.md) | 16 | [Certificates](documentation/contributing/16-certificates.md) |
| 6 | [Commits](documentation/contributing/06-commits.md) | 17 | [Packages](documentation/contributing/17-packages.md) |
| 7 | [Pull Requests](documentation/contributing/07-pull-requests.md) | 18 | [Logs](documentation/contributing/18-logs.md) |
| 8 | [Code Style](documentation/contributing/08-code-style.md) | 19 | [GitHub Configuration](documentation/contributing/19-github-config.md) |
| 9 | [Documentation Guide](documentation/contributing/09-documentation-guide.md) | 20 | [AI Usage](documentation/contributing/20-ai.md) |
| 10 | [Versioning](documentation/contributing/10-versioning.md) | 21 | [FAQ](documentation/contributing/21-faq.md) |
| 11 | [Releases](documentation/contributing/11-releases.md) | 22 | [Learn More](documentation/contributing/22-learn-more.md) |

Root guide: [`CONTRIBUTING.md`](CONTRIBUTING.md) · AI agent rules: [`AGENTS.md`](AGENTS.md)

---

<a id="how-to-contribute"></a>
## 🤝 How to Contribute

```bash
# Branch from develop
git checkout develop && git pull
git checkout -b Feature/123-short-description

# Commit (validated by commitlint)
git commit -m "#123 feat: add offline downloads with media3"

# Push and open a PR against develop using the template (Phone vs TV section required)
```

- **Branches:** `Feature/*` · `Fix/*` · `Refactor/*` · `Docs/*` · `release/X.Y.Z` · `hotfix/*` — see [Branching Strategy](documentation/contributing/05-branching.md)
- **Commits:** `feat` | `fix` | `refactor` | `docs` | `style` | `test` | `chore` with `#<issue>` matching the branch — see [Commits](documentation/contributing/06-commits.md)
- **PRs:** base `develop`, title = branch name, full template + phone/TV evidence (PASS/PASS with focus) — see [Pull Requests](documentation/contributing/07-pull-requests.md)
- **Merges:** `develop` 1 approval · `main`/`release/*` 2 approvals

> New to the team? Start with: **Requirements → Getting Started → Workflow**.

---

<a id="ownership"></a>
## 📄 Ownership

Private **MiTeVe** project. Internal team use; the source code is not distributed without authorization.

<p align="center"><sub>© 2026 MiTeVe</sub></p>
