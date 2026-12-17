# GitHub Configuration (.github/)

> What is in `.github/`, what each file is for, and how it is configured in MiTeVe-APK.

---

## Structure

```text
.github/
├── pull_request_template.md      # PR template (user story + Phone vs TV)
├── ISSUE_TEMPLATE/
│   ├── config.yml                # Blocks blank issues + link to CONTRIBUTING
│   ├── bug_report.yml            # Report Bug (label Bug + form-factor)
│   ├── feature_request.yml       # Request Feature (label Solicitud + twins)
│   └── task.yml                  # Create Task (no label + form-factor)
└── workflows/
     ├── ci.yml                   # Robot: assembleDevDebug + tests + lint
     ├── commitlint.yml           # Robot: commits + PR title
     ├── branch-lint.yml          # Robot: branch name
     └── auto-assign.yml          # Robot: reviewer + assignee + labels/form-factor
```

---

## Pull Request Template

`.github/pull_request_template.md`: user story (`As/I want/So that`), description, changes,
how to test, criteria, screenshots **+ mandatory `Phone vs TV` section**:

- Mobile PASS (screenshot) · TV PASS (screenshot + focus) · `assembleDevDebug` green.

See [Pull Requests](07-pull-requests.md).

---

## Issue Templates

| Form | Label | Key fields |
| ---- | ----- | ---------- |
| Bug | `Bug` | description, steps, expected, actual, **target**, **form-factor** (Phone/TV/Both, required), **version** (versionCode/dev flavor), phone/TV screenshots, TV focus notes |
| Feature | `Solicitud` | As/I want/So that story, description, criteria, **phone-twin + tv-twin** (required or parity-phone-tv justification), form-factor, target, mockups |
| Task | (no label) | description, tasks, target, form-factor |

**Targets**: Player, Downloads, Auth, Navigation, Sync, TV-Focus, Performance, Release, General.

---

## Workflows

### `ci.yml` — builds the APK

`push`/`pull_request` triggers on `develop`/`main`: JDK 17 + Android SDK 36 →
`app:assembleDevDebug` → `app:connectedDevDebugAndroidTest` (**allow-failure** with a warning if
there is no emulator) → `app:lintDevDebug`.

### `commitlint.yml` — commits and title

Validates `#<issue> <type>:` + branch↔commit correlation + `Docs/*` only `docs:` +
PR title = branch (except checkpoints `develop → main`, `main → release/*`).

### `branch-lint.yml` — branch name

Regex `^(Feature|Fix|Refactor|Docs)/[0-9]+-[a-z0-9-]+$`, exempt `main`/`develop`/`release/*`/`hotfix/*`.

### `auto-assign.yml` — automatic assignment

When a PR is opened (including draft): reviewer **`sh4dow18`** (unless they are the author),
assignee = author, and copies the **labels + form-factor** from issue `Tipo/123-desc`
(form-factor is detected in the issue body and added as `form-factor: Phone|TV|Both`).

---

## Project board (manual)

There is no workflow for the board: create the **`MiTeVe-APK`** Project on GitHub and enable
**Auto-add** as in VIMAX 18 (Project → `...` → Workflows → Auto-add to project),
so issues/PRs enter the board on their own without automation in this repo.
