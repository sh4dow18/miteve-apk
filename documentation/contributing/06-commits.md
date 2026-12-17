# Commit Conventions

> Format, types and best practices (same as dh-vimax).

---

## Message format

```text
#<issue> <type>: <description>
```

### Examples (real ones from the APK domain)

```text
#123 feat: add offline downloads with media3
#124 fix: resolve tv focus loss in player controls
#125 refactor: share player uistate between mobile and tv
#126 docs: update contributing guide for apk
```

---

## Commit types

| Type | Purpose | Example |
| ---- | ------- | ------- |
| `feat` | New feature | `#123 feat: add offline downloads with media3` |
| `fix` | Bug fix | `#124 fix: resolve tv focus loss in player controls` |
| `refactor` | Refactoring without behavior change | `#125 refactor: share player uistate between mobile and tv` |
| `docs` | Documentation changes | `#126 docs: update contributing guide for apk` |
| `style` | Formatting (ktfmt, no code change) | `#127 style: apply ktfmt to downloads feature` |
| `test` | Add or modify tests | `#128 test: add turbine test for downloads viewmodel` |
| `chore` | Maintenance | `#129 chore: bump agp to 8.9.1` |

---

## Rules

1. **Always include the issue number at the start** (`#123 ...`, never without `#`).
2. **One commit = one logical change** (don't mix feature + fix in one).
3. **Descriptive message** (`#124 fix: resolve tv focus loss...`, not `#124 fix: change code`).
4. **In English**, lowercase after the type, no trailing period.

---

## Automatic validation

`commitlint.yml` validates on every PR:

- Format `^#[0-9]+ (feat|fix|refactor|docs|style|test|chore): .+` (also allows squash `Fix/123-... (#PR)` and `Merge ...`).
- That the commit's `#` matches the branch's `#` (in `Fix/123-...` only `#123 ...`).
- In `Docs/*` only `docs: ...`.
- PR title = exact branch name (except checkpoints `develop → main`, `main → release/*`).

---

## What NOT to commit

| File / Folder | Reason |
| ------------- | ------ |
| `local.properties` | SDK path + keystore passwords |
| `*.jks`, `*.keystore` | Play Store signing keys |
| Local `google-services.json` with real data | Credentials |
| `build/` | Gradle artifacts |
| Personal `.idea/`, local `*.iml` | Local IDE config |
| `keystore.properties` with real passwords | Secrets |

---

## Verify before committing

- [ ] `./gradlew app:assembleDevDebug` green
- [ ] Tested on phone **and** TV emulator (if UI is touched)
- [ ] The message follows `#<issue> <type>: <desc>` in English
- [ ] No secrets included (`local.properties`, keystore)
- [ ] The commit is atomic (a single logical change)
