# Releases

> How to cut Play Store releases of MiTeVe-APK (tracks + TV banner).

---

## When

- Every **2-3 weeks**: PR `develop → main` → QA apk → `release/X.Y.Z` branch.
- Hotfix: from `main` (or `release/X.Y.Z` if it is not the latest) → `hotfix/X.Y.(Z+1)` → QA → `release/X.Y.(Z+1)`.

---

## Step by step

### 1. Freeze the version

On the `release/X.Y.Z` branch, align the version (see [Versioning](10-versioning.md)):

```kotlin
versionCode = 2
versionName = "1.0.0"
```

`versionName` in sync with miteve-web (`package.json`) and miteve-api.

### 2. Generate the signed bundle

With the keystore from `local.properties` configured (see [Getting Started](02-getting-started.md)):

```bash
./gradlew app:bundleProdRelease
# Output: app/build/outputs/bundle/prodRelease/app-prod-release.aab
```

### 3. Release QA

- Install `app-prod-release` (or equivalent `devDebug`) on **phone + TV emulator**.
- Checklist: login, player, offline downloads, D-pad + focus, overscan, Leanback banner on the TV launcher.
- Phone + TV screenshots for the Play Store listing.

### 4. Upload to Play Console (tracks)

| Track | When | Who |
| ----- | ---- | --- |
| **Internal** | Every new release (team testing) | Dev |
| **Closed** | External QA / beta | QA |
| **Production** | Only after QA PASS on internal/closed | Release manager |

Upload the `.aab` to the corresponding track with changelog notes.

### 5. Store listing (phone + TV)

Mandatory on every release that touches UI:

- **Phone** screenshots (minimum 2).
- **TV** screenshots (minimum 2) + verification of the **`android:banner`** on the Leanback launcher.
- Description in Spanish with the visible changes.

### 6. Create the release on GitHub

1. GitHub → Releases → **Draft a new release**.
2. Tag `vX.Y.Z` (only from the UI, target `release/X.Y.Z`).
3. **Generate release notes** → reorganize by category (feat/fix/refactor/docs/chore).
4. Add the publication date and the Play tracks reached.
5. Attach the `.aab` (optional if it is already on Play) and publish.

---

## Alpha Release (no QA)

If, due to the calendar, it is uploaded without full QA:

- `release/X.Y.Z-Alpha` branch, tag `vX.Y.Z-Alpha`.
- Only to the **Internal** track, marked as Alpha in the notes.
- The next stable release must pass full QA.

---

## Notes

- **Always** create the GitHub release **before** promoting to Production.
- The tag must match `versionName`; the `versionCode` must be greater than the previous one.
- **Never** create tags from the command line.
- The keystore and `local.properties` are **never** committed.
