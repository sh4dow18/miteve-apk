# Versioning

> How to manage `versionCode`/`versionName` in MiTeVe-APK, in sync with miteve-web and miteve-api.

---

## Where the version lives

| Field | File | Example |
| ----- | ---- | ------- |
| `versionCode` | `app/build.gradle.kts` (`defaultConfig`) | `2` (always incremental) |
| `versionName` | `app/build.gradle.kts` (`defaultConfig`) | `"1.0.0"` (SemVer) |

```kotlin
defaultConfig {
    versionCode = 2
    versionName = "1.0.0"
}
```

---

## Sync rules (see `version-tag`)

1. APK `versionName` = same `X.Y.Z` as `package.json` (miteve-web) and the backend version (miteve-api/new-api).
2. `versionCode` **only goes up** (Play Store rejects repeated or lower versionCodes).
3. Change the version **only** in `release/*` or `hotfix/*` branches, never in a Feature.
4. The tag is created **only from the GitHub UI** when publishing the release (`vX.Y.Z`), never locally.

| Change | versionName | versionCode | Branch |
| ------ | ----------- | ----------- | ------ |
| Fix | `1.0.0` → `1.0.1` | `2` → `3` | `hotfix/1.0.1-...` |
| Feature | `1.0.1` → `1.1.0` | `3` → `4` | `release/1.1.0` |
| Breaking | `1.1.0` → `2.0.0` | `4` → `5` | `release/2.0.0` |

---

## Verification

```bash
./gradlew app:assembleProdRelease
# The generated AAB/APK must report the new versionCode/versionName
```

---

## Common errors

| Error | Solution |
| ----- | -------- |
| Play rejects the upload (`version code already used`) | Bump `versionCode` (+1) |
| `versionName` does not match web/api | Align all 3 before the release |
| Tag created locally | Delete it and create it only in GitHub UI when making the release |
