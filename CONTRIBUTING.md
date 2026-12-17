# Contributing to MiTeVe-APK

> Reference guide for the native MiTeVe-APK team.

---

## What is MiTeVe-APK

**MiTeVe-APK** is MiTeVe's native app for Android (**Kotlin + Compose + Compose TV**),
distributed as a **single APK with dual phone/TV launcher**:

| Piece | Role |
| ----- | ---- |
| `MobileActivity` | Phone launcher (`LAUNCHER`): touch, PiP, downloads, notifications |
| `TvActivity` | TV launcher (`LEANBACK_LAUNCHER` + `android:banner`): D-pad, visible focus, overscan |
| Shared ViewModels + `UiState` | Same logic and state in both twins (e.g.: `PlayerUiState`, `DownloadsUiState`) |
| `new-api` backend | REST API (`BuildConfig.API_HOST`: dev `api.host.dev` in `local.properties`, prod `https://miteve.ddnsfree.com/new-api`) |

Every feature exists as **phone + TV twins** with the same state (see `parity-phone-tv`).
Example: `PlayerMobileScreen` (Mobile) and `PlayerTvScreen` (TV) consume the same `PlayerViewModel`
with Media3/ExoPlayer + Room + WorkManager (see `player-offline`).

---

## Project architecture

```text
presentation (Mobile + TV) ──▶ domain ◀── data
```

| Layer | Content | Responsibility |
| ----- | ------- | -------------- |
| `presentation/` | `MobileActivity`, `TvActivity`, shared `MiteveNavGraph` (`isTv` flag), Screens, ViewModels | Phone + TV UI, `UiState`/`Intent` |
| `domain/` | Use cases, models, repositories (interfaces) | Business logic without Android |
| `data/` | Retrofit, Room, DataStore, Media3, WorkManager | Network, offline cache, downloads |

Dependency rule: `presentation → domain ← data`. The UI never talks to network/DB
directly: everything goes through use cases + repositories.

---

## Purpose of this guide

- Standardize phone + TV development.
- Facilitate onboarding (what to install, how to build `devDebug`, how to test on both emulators).
- Maintain quality (CI checks, conventions, phone/TV parity on every PR).

---

## Who it is for

- **Current team**: quick reference for processes and conventions.
- **New joiners**: onboarding (read in order 01 → 02 → 04).
- **External contributors**: how to contribute without breaking parity or signing.

---

## How to use this guide

### For new members

1. [Requirements](documentation/contributing/01-requirements.md) — Android Studio + JDK 17 + SDK 36 + phone/TV emulators.
2. [Getting Started](documentation/contributing/02-getting-started.md) — clone, dev/prod flavors, `local.properties` + keystore fix, `assembleDevDebug`.
3. [Workflow](documentation/contributing/04-workflow.md) — issue → branch → phone+TV → PR → QA apk → squash.

### For current members

- [Branching Strategy](documentation/contributing/05-branching.md) · [Commits](documentation/contributing/06-commits.md) · [Pull Requests](documentation/contributing/07-pull-requests.md) (Observations format + phone/TV matrix).
- [AI Usage](documentation/contributing/20-ai.md) · [Frequently Asked Questions](documentation/contributing/21-faq.md).

---

## Table of Contents

| # | Section | Description |
| - | ------- | ----------- |
| 1 | [Requirements](documentation/contributing/01-requirements.md) | Android Studio, JDK 17, SDK 36, phone/TV emulators |
| 2 | [Getting Started](documentation/contributing/02-getting-started.md) | Clone, dev/prod flavors, keystore fix, `assembleDevDebug` |
| 4 | [Workflow](documentation/contributing/04-workflow.md) | Issue → branch → phone+TV → PR → QA apk → squash (release with Leanback screenshots) |
| 5 | [Branching Strategy](documentation/contributing/05-branching.md) | Naming `Tipo/<issue>-desc` |
| 6 | [Commit Conventions](documentation/contributing/06-commits.md) | `#<issue> <type>:` in English |
| 7 | [Pull Requests](documentation/contributing/07-pull-requests.md) | Observations + phone/TV matrix |
| 8 | [Code Style](documentation/contributing/08-code-style.md) | ktfmt, compose-structure, theming `#141414` |
| 10 | [Version Control](documentation/contributing/10-versioning.md) | versionCode/Name in sync with web+api |
| 11 | [Releases](documentation/contributing/11-releases.md) | Play tracks + TV banner |
| 19 | [GitHub Configuration](documentation/contributing/19-github-config.md) | `.github/` map + MiTeVe-APK Project with Auto-add (like VIMAX 18) |
| 20 | [AI Usage](documentation/contributing/20-ai.md) | Prompts + skills |
| 21 | [Frequently Asked Questions](documentation/contributing/21-faq.md) | Common solutions |
| 22 | [Learn More](documentation/contributing/22-learn-more.md) | Technical index by goal |
