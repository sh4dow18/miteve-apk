# Workflow

> Full development cycle in native MiTeVe-APK: issue → branch → phone+TV → PR → QA apk → squash.

---

## Development flow diagram

```text
┌────────┐    ┌────────┐    ┌─────────────┐    ┌────────┐    ┌────────┐    ┌────────┐    ┌────────┐    ┌────────┐
│ Issue  │───▶│ Branch │───▶│ Code phone  │───▶│ Commit │───▶│ Push   │───▶│ PR     │───▶│ Review │───▶│develop │
│ (task) │    │(create)│    │ + TV twin   │    │ (save) │    │(upload)│    │(create)│    │(review)│    │(update)│
└────────┘    └────────┘    └─────────────┘    └────────┘    └────────┘    └────────┘    └────────┘    └────────┘
                                                        │ QA apk on emulators │
                                                        └─────────────────────┘
```

---

## Release flow diagram

```text
                      develop
                         │
                         │ (every 2-3 weeks)
                         ▼
                     PR to main
                         │
                         ▼
              ┌─────────────────────┐
              │ QA apk devDebug on  │
              │ phone+TV emulators  │
              └─────────┬───────────┘
                         │
          ┌──────────────┴──────────────┐
          │                             │
          ▼                             ▼
    ┌───────────┐                ┌────────────┐
    │ Approved  │                │ Not approved│
    └─────┬─────┘                └─────┬──────┘
          │                             │
          ▼                             │
 ┌─────────────────┐                    │
 │ release/X.Y.Z   │                    │
 └────────┬────────┘                    │
          │                             │
          ▼                             │
    ┌───────────┐                       │
    │  Release  │                       │
    └───────────┘                       │
                                        │
           ┌────────────────────────────┘
           │
           ▼
  Back to develop to fix
  and repeat the cycle
```

Release = signed `bundleProdRelease` + screenshots **phone and TV (with Leanback banner)**.
See [Releases](11-releases.md).

---

## Hotfix flow

If there is an error in production:

```text
If there is an error in production:
        │
        ├─── Release is NOT the latest ──▶ Create branch from release/X.Y.Z
        │
        └─── Release IS the latest ─────▶ Create branch from main
                                              │
                                              ▼
                                     ┌─────────────────┐
                                     │ hotfix/X.Y.(Z+1)│
                                     └────────┬────────┘
                                              │
                                              ▼
                                     ┌──────────────┐
                                     │ QA apk approves│
                                     └──────┬───────┘
                                            │
                                            ▼
                                   ┌─────────────────┐
                                   │ release/X.Y.(Z+1)│
                                   └─────────────────┘
```

---

## Detailed steps

### 1. Issue

All work starts with an issue (Bug, Request or Task). Always specify:

- **Goal**: Player, Downloads, Auth, Navigation, Sync, TV-Focus, Performance, Release, General.
- **Form-factor**: Phone, TV or Both.
- In features: **phone-twin + tv-twin** (or justification per parity-phone-tv).

### 2. Branch

```bash
git checkout develop
git pull origin develop
git checkout -b Feature/123-player-offline-downloads
```

See [Branching Strategy](05-branching.md).

### 3. Code (phone + TV)

Develop the feature in **both twins** with the same shared `UiState`:

- Phone: `MobileActivity` → shared `MiteveNavGraph(navController, isTv = false, ...)` → `PlayerMobileScreen` (touch, PiP).
- TV: `TvActivity` → same shared `MiteveNavGraph(navController, isTv = true, ...)` → `PlayerTvScreen` (D-pad, visible focus, overscan).
- State: `PlayerUiState` in the shared ViewModel; the `data` layer exposes Media3 + Room + WorkManager (see `player-offline`).

Test on **both emulators** before committing.

### 4. Commit

```bash
git add .
git commit -m "#123 feat: add offline downloads with media3"
```

See [Commit Conventions](06-commits.md).

### 5. Push

```bash
git push origin Feature/123-player-offline-downloads
```

### 6. Pull Request

Create PR against `develop` from GitHub:

- **Title**: exact branch name.
- **Description**: full template (User Story, Description, Changes made, How to test, Acceptance Criteria, Screenshots **+ `Phone vs TV` section**).

See [Pull Requests](07-pull-requests.md).

### 7. Review

- Automatic checks green (CI assemble + lint, commitlint, branch-lint).
- Observations in **Observations + phone/TV matrix** format (see [Pull Requests](07-pull-requests.md)).
- `auto-assign.yml` assigns reviewer (`sh4dow18`) and inherits labels + form-factor from the issue.

### 8. QA apk + Merge

1. QA installs the `devDebug` APK on phone + TV emulators.
2. Validates the PR's phone/TV matrix (including D-pad focus and overscan on TV).
3. After approval → **Squash and Merge** to `develop` → delete the branch.

---

## Main branches

| Branch | Purpose |
| ------ | ------- |
| `main` | Latest stable version approved by QA |
| `develop` | Active development base |
| `Feature/*` | New features (phone + TV) |
| `Fix/*` | Bug fixes |
| `Refactor/*` | Refactoring |
| `Docs/*` | Documentation only |
| `release/*` | Production release (traceability) |
| `hotfix/*` | Urgent production fix |

---

## Quick flow (summary)

```bash
# 1. Update develop
git checkout develop && git pull

# 2. Create branch
git checkout -b Feature/123-player-offline-downloads

# 3. Develop phone + TV and test on both emulators

# 4. Commit and push
git add . && git commit -m "#123 feat: add offline downloads with media3"
git push origin Feature/123-player-offline-downloads

# 5. Create PR on GitHub against develop (with Phone vs TV section)

# 6. QA apk → squash merge → delete branch
git branch -d Feature/123-player-offline-downloads
```
