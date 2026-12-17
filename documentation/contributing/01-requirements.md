# Requirements

> Tools, versions and configurations needed to work on native MiTeVe-APK.

---

## Required tools

| Tool | Minimum version | Purpose |
| ---- | --------------- | ------- |
| Android Studio | Ladybug or higher | Main IDE (phone + TV) |
| JDK | 17 | Build with AGP 8.9.1 (`sourceCompatibility JavaVersion.VERSION_17`, `jvmToolchain(17)` in `app/build.gradle.kts`) |
| Android SDK | API 36 (compileSdk 36, build-tools 36.0.0) | Build (`compileSdk = 36`) |
| Git | Latest version | Version control |

---

## Required emulators

You need **both** profiles, because every PR requires phone + TV evidence:

| Profile | Suggested configuration | Used for |
| ------- | ----------------------- | -------- |
| Phone | Pixel 6, API 35, Play Store | `MobileActivity`, touch, PiP, downloads |
| TV | Android TV 1080p, API 35 | `TvActivity` LEANBACK, D-pad, focus, overscan |

Create both from Device Manager before the first build.

---

## Recommended tools

| Tool | Purpose |
| ---- | ------- |
| **Figma** | Phone + TV mockups (every feature ships both variants) |
| **Postman** | Test `BuildConfig.API_HOST` (new-api backend) |
| **OpenCode** | AI agent for development |
| GitKraken / GitHub Desktop | Graphical Git |

---

## Repository permissions

| Role | Permissions |
| ---- | ----------- |
| **Developer** | Clone, push, create PRs, approve PRs, issues, branch management |
| **Administrator** | Everything above + settings, branch protection, collaborators |

---

## Git configuration

```bash
git --version
git config user.name "Tu Nombre"
git config user.email "tu.email@ejemplo.com"
```

---

## Environment verification

- [ ] Android Studio installed with SDK API 36
- [ ] JDK 17 active (`java -version`)
- [ ] Phone emulator created
- [ ] TV emulator (Leanback) created
- [ ] `local.properties` with `sdk.dir` and keystore data (see [Getting Started](02-getting-started.md))
- [ ] Access to the `sh4dow18/miteve-apk` repo on GitHub
- [ ] Git configured with your identity
