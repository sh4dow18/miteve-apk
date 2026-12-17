# Learn More

> End of general information. Advanced technical documentation for MiTeVe-APK.

If you made it this far, you have already reviewed [CONTRIBUTING.md](../../CONTRIBUTING.md) and the
[contributing](.) guides. Now continue with the technical documentation by area.

---

## Technical documentation by goal

| Area | Topics |
| ---- | ------ |
| Player | `player-offline`: Media3 ExoPlayer DASH, Mobile touch + PiP vs TV D-pad |
| Downloads | `download-manager-ux`: list, progress, pause, quotas, Wi-Fi only |
| Auth | `api-client-auth` (JWT, `BuildConfig.API_HOST`), `biometric-auth` (adult profiles) |
| Navigation | `navigation-pattern`: shared phone/TV nav graph, deep links, guards |
| Sync | `room-sync`: Room + WorkManager against new-api |
| TV-Focus | `compose-tv-pattern`: focus, overscan, Leanback, banner |
| Performance | `baseline-performance`: R8, Baseline Profiles, startup < 2s |
| Release | `play-store-release` + `version-tag`: tracks, signing, versioning |
| General | `error-handling-android`, `crashlytics-analytics`, `firebase-messaging`, `permissions-notifications`, `cast-connect`, `applinks-assetlinks` |

---

## Folder structure (target)

```text
app/src/main/kotlin/app/miteve/
├── presentation/      # MobileActivity, TvActivity + shared MiteveNavGraph
│   ├── feature/
│   │   ├── player/    # PlayerMobileScreen + PlayerTvScreen + PlayerViewModel (shared UiState)
│   │   ├── downloads/ # DownloadsScreen + DownloadsTvScreen + DownloadManager
│   │   ├── auth/
│   │   └── ...
│   ├── navigation/
│   ├── components/
│   ├── session/
│   └── startup/
├── domain/            # Use cases + models (no Android)
├── data/              # Retrofit (API_HOST), Room, DataStore, Media3, WorkManager
├── di/                # Dependency injection modules
└── core/              # analytics, auth, device, error, network, result, ui/theme (Material3 dark #141414 tokens)
```

---

## Adding new documentation

1. Create the file in `documentation/contributing/...` according to the area.
2. Update the table in this file.
3. Update the link in `CONTRIBUTING.md` if applicable.
