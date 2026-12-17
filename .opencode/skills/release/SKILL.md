---
name: release
description: Use when publishing a miteve-apk release on GitHub (no Play Store) with the release keystore from local.properties, versionCode/Name sync with web+api, assembleProdRelease, gh release create vX.Y.Z with only the APK asset under a fixed name for the latest/download URL, and AFTVnews Downloader code for TV installs.
license: MIT
compatibility: opencode
---

# Release — GitHub-only release execution

This skill covers ONLY executing a release on GitHub: signing, version sync check, release branch, signed APK, `gh release create` with the single APK asset, and first-time install helpers (AFTVnews code, QR). It does NOT define version policy (`version-tag`), Gradle mechanics (`gradle-build-run-apk`), secrets storage (`conn-secrets-android`), or QA flows (`apply-qa-apk`).

Trigger phrases: "generar release", "publicar versión", "subir la apk", "crear el release en GitHub".

Distribution is GitHub Releases only: the app never goes to the Play Store (single APK, dual launcher `MobileActivity` + `TvActivity`). `bundleRelease`/AAB and Play tracks do NOT apply here.

## 1. Keystore (before anything)

- Release keys come ONLY from `local.properties` (gitignored), wired in `app/build.gradle.kts` as `store.file`, `store.password`, `key.alias`, `key.password`. Never hardcode paths or keys; never commit them (`conn-secrets-android`).
- If `store.file` is missing, the build falls back to the debug key: valid for local testing, FORBIDDEN for a public release. STOP and ask the user for the keystore.
- Verify: `./gradlew app:signingReport` shows the release SHA-1/SHA-256. Same keystore forever: a changed signature means users cannot update over the old install.

## 2. Version (see `version-tag`)

- Only on `release/X.Y.Z` or `hotfix/*`: `versionCode` +1 (monotonic, never reused) and `versionName = X.Y.Z` in `app/build.gradle.kts`, in sync with `miteve-web` `package.json` and `miteve-api`.
- Never bump versions on feature branches.

## 3. Branch flow (see `git-flow`)

1. `develop` green and merged into the release point.
2. Create `release/X.Y.Z` from `develop` (exempt from branch naming), push `-u origin`.
3. Version bump commit on the release branch: `#<issue> chore: bump version X.Y.Z`.
4. PR `release/X.Y.Z` → `main` titled `vX.Y.Z` (release PRs use the version, not the branch name) with the `Phone vs TV` section (`pr-description`); merges to `main`/`release/*` need 2 approvals.

## 4. Build the APK

```bash
./gradlew app:assembleProdRelease
```

- `prod` flavor is the public one (production API hosts). `dev` release is only for internal testing.
- Output: `app/build/outputs/apk/prod/release/app-prod-release.apk`. Keep `app/build/outputs/mapping/prodRelease/mapping.txt`.
- Rename the artifact to a FIXED asset name before uploading. Every release uploads the APK as `miteve.apk`, always, never the default `app-prod-release.apk` filename:
  ```powershell
  Copy-Item app/build/outputs/apk/prod/release/app-prod-release.apk miteve.apk
  ```
  With a constant name, `https://github.com/sh4dow18/miteve-apk/releases/latest/download/miteve.apk` always serves the newest APK, so install codes/links never change.

## 5. Release notes

`--notes-file release-notes.md`, short and user-facing (Spanish), with this shape:

```markdown
## Miteve X.Y.Z
### Novedades
- ...
### Instalar
- Teléfono: descargá el APK y habilitá "Instalar apps desconocidas" para el navegador.
- TV: abrí Downloader e ingresá el código <CODE>.
### Requisitos
- Android 8+ (minSdk 26). Un solo APK para teléfono y TV.
```

Full compare link: `https://github.com/sh4dow18/miteve-apk/compare/vPREV...vX.Y.Z`.

## 6. Create the release with `gh` (no browser)

Prerequisite: `gh auth status` OK; otherwise STOP and ask the user to run `gh auth login`.

Review version, branch, notes and asset with the user, and only with explicit OK run:

```bash
gh release create vX.Y.Z --target release/X.Y.Z --title "Miteve X.Y.Z" --notes-file release-notes.md miteve.apk
```

- Two valid paths per AGENTS.md: GitHub UI or `gh release create` (which creates the tag on GitHub from the target branch). Never `git tag` locally. The skill defaults to `gh` (dh-vimax flow); use the UI when the user prefers it.
- Verify afterwards: `gh release view vX.Y.Z` shows the tag, target, notes and exactly one asset (`miteve.apk`).

## 7. First-time install (distribution)

Phone:
- Open the release link in the browser → download → "Install unknown apps" for the browser → install.
- Easiest: QR code pointing to the latest/download URL (or a small GitHub Pages landing page with instructions phone/TV).

TV (Android TV / Google TV):
1. Install **Downloader** (AFTVnews) from the TV Play Store.
2. Enable "install unknown apps" for Downloader (Settings → Apps → Security & restrictions → Unknown sources).
3. Generate a numeric code once at `go.aftvnews.com` with the latest/download URL, and type only the number in Downloader.
- The AFTVnews code is public forever: never point it at a private file or a URL with tokens.
- If the repo/asset name changes, the URL changes: regenerate the code.

## 8. Pre-release checklist (all ✅ or do not publish)

- [ ] `gh auth status` OK
- [ ] release `signingConfig` resolves (`signingReport`), never the debug key for public
- [ ] `versionCode` bumped, `versionName` == web + api
- [ ] `assembleProdRelease` green; `mapping.txt` saved
- [ ] asset uploaded as `miteve.apk` (never the default filename)
- [ ] notes reviewed; tag/target reviewed with the user
- [ ] `gh release view vX.Y.Z` verified after upload
- [ ] AFTVnews code resolves to the latest/download URL (check `aftv.news/<code>` in a browser)
- [ ] install tested on phone + TV emulator/real device

## Out of scope

- Do NOT define version numbers or changelog policy here. See `version-tag`.
- Do NOT use Play Console, AAB or tracks: GitHub Releases only.
- Do NOT create local tags with `git tag` or publish releases from the browser without the user's OK.
- Do NOT define QA adversarial flows here. See `apply-qa-apk`.
- Do NOT use WebView for release screens.
