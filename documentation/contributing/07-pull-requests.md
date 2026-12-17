# Pull Requests

> How to create, review and merge PRs in MiTeVe-APK (Observations + phone/TV matrix format).

---

## Create a PR

PRs are **always created from the GitHub interface**:

1. Push your branch to the remote.
2. GitHub → Pull requests → New pull request.
3. Base: `develop`; compare: your branch.
4. Title = **exact branch name** (e.g. `Feature/123-player-offline-downloads`).
5. Description = full template (**do not delete sections**).
6. Create pull request (drafts work too: `auto-assign` also runs).

---

## PR description

The description comes pre-filled from `.github/pull_request_template.md`:

```markdown
# Pull Request

## User Story

**As** / **I want** / **So that**

## Description
## Changes made
## How to test
## Acceptance Criteria
## Screenshots (if applicable)

## Phone vs TV

- [ ] Mobile PASS (screenshot attached)
- [ ] TV PASS (screenshot + D-pad focus notes, no overscan cropping)
- [ ] Automated command: `./gradlew app:assembleDevDebug` green (and `app:connectedDevDebugAndroidTest` if applicable)
```

| Section | Required |
| ------- | -------- |
| User Story | Yes (`As / I want / So that`) |
| Description | Yes |
| Changes made | Yes (`- ` list) |
| How to test | Yes (steps `1. 2. 3.`, indicate phone/TV emulator) |
| Acceptance Criteria | Yes (`- [ ]` checklist) |
| Screenshots | Yes if UI is touched (phone **and** TV) |
| Phone vs TV | Yes, always (all 3 checks) |

### Example

```markdown
# Pull Request

## User Story

**As** a user with an adult profile
**I want** to download an episode to watch it offline
**So that** I can watch it without a connection on phone and TV

## Description

Download manager with Media3 + WorkManager (unmetered Wi-Fi only, charging not
required), same DownloadsUiState on Mobile and TV.

## Changes made

- DownloadManager with WorkManager (unmetered Wi-Fi constraint only; no charging constraint)
- DownloadsScreen (Mobile, touch) + DownloadsTvScreen (TV, D-pad)
- Room: Download entity + DAO with progress

## How to test

1. Phone emulator devDebug → Downloads → download an episode over Wi-Fi
2. TV emulator devDebug → Downloads → navigate with D-pad, focus always visible
3. Turn off network → play from downloads (offline player)

## Acceptance Criteria

- [ ] Download only over Wi-Fi
- [ ] Same UiState on phone and TV
- [ ] D-pad focus is never lost on TV

## Screenshots (if applicable)

Phone screenshot + TV screenshot attached.

## Phone vs TV

- [x] Mobile PASS (screenshot attached)
- [x] TV PASS (screenshot + focus verified with D-pad)
- [x] Automated command: `./gradlew app:assembleDevDebug` green
```

---

## Review process

### 1. Automatic checks

| Check | Workflow | What it does |
| ----- | -------- | ------------ |
| CI | `ci.yml` | `assembleDevDebug` + `connectedDevDebugAndroidTest` (tolerant without emulator) + `lintDevDebug` |
| Commitlint | `commitlint.yml` | Commits `#<issue> <type>:` + PR title = branch |
| Branch Lint | `branch-lint.yml` | Branch `Type/123-desc` |
| Auto Assign | `auto-assign.yml` | Reviewer `sh4dow18` + assignee + issue labels/form-factor |

The PR is not merged if any required check fails.

### 2. Code review

At least **1 approval**. The reviewer verifies quality, conventions
(`kotlin-format-android`/`compose-structure`), phone/TV parity and absence of regressions.

---

## PR observations

When there are points to fix, the reviewer leaves **a single general comment** in the standard format. No scattered or inline-only observations.

### Required format

```markdown
# Observations (DD Month YYYY HH:MMam/pm)
During the review of the changes made in this Pull Request, the following points that must be addressed were identified.

## [Location / Feature / Screen]

### [Category]

- [Description: what was found, what problem it causes and what is expected.]

## Phone/TV matrix

| Case | Phone | TV | Notes |
| ---- | ----- | -- | ----- |
| Download over Wi-Fi | ✅ PASS | ✅ PASS | ... |
| D-pad focus in player | N/A | ❌ FAIL: focus is lost in Controls | See note 1 |
| Overscan DownloadsTvScreen | N/A | ✅ PASS | ... |
```

Most common categories: Functionality, TV-Focus, Overscan/TV Design, Architecture
(`presentation → domain ← data`), Business Rules, Code, Performance, Translations.

### Rules

1. One observation per bullet, with the 3 elements (found → problem → expected).
2. Be specific: screen, steps, screenshot or criterion that fails.
3. The **phone/TV matrix** is required if the PR touches UI.
4. If there are no observations, the comment is not left: approve directly.
5. If there are observations, do not approve until they are re-validated (new header with date/time).

---

## Merge a PR

Recommended method: **Squash and Merge** (clean history) → delete the branch:

```bash
git checkout develop
git pull origin develop
git branch -d Feature/123-player-offline-downloads
```

---

## PR size

| Size | Lines | Example |
| ---- | ----- | ------- |
| Small | 1-100 | TV focus fix |
| Medium | 100-500 | Feature with phone/TV twin |
| Large | 500+ | Nav graph refactor (avoid; split) |

---

## Common mistakes

| Mistake | Fix |
| ------- | --- |
| PR against wrong branch | Close and reopen against `develop` |
| Missing Phone vs TV section | Complete it with real screenshots |
| Phone evidence only | Test on TV emulator and attach focus/overscan |
| Conflicts | Rebase with develop and push |
