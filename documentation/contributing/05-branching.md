# Branching Strategy

> Naming convention and branching flow in MiTeVe-APK (same as dh-vimax).

---

## Base branch

The main development branch is **`develop`**. All branches start from `develop` and merge back into it.

```text
develop ─────●─────●─────●─────●─────●─────●─────●──────
               \         /       \         /
                ●───────●         ●───────●
             Feature/123        Fix/456
```

---

## Naming convention

### General format

```text
Type/<issue>-short-description
```

### Branch types

| Type | Purpose | Example |
| ---- | ------- | ------- |
| `Feature/` | New features | `Feature/123-player-offline-downloads` |
| `Fix/` | Bug fixes | `Fix/124-tv-focus-player-controls` |
| `Refactor/` | Refactoring | `Refactor/125-migrate-nav-graph-tv` |
| `Docs/` | Documentation only | `Docs/126-update-contributing-apk` |

> **Docs note:** in `Docs/123-...` branches only `#123 docs: ...` commits are allowed.

### Naming rules

1. **Always include the issue number**.
2. Short description: maximum 4-5 words.
3. Separator: hyphen `-` between words.
4. No special characters: only letters, numbers and hyphens.
5. Lowercase in the description.

### Real project examples

```text
Feature/123-player-offline-downloads
Fix/124-tv-focus-player-controls
Refactor/125-migrate-nav-graph-tv
Docs/126-update-contributing-apk
Fix/127-auth-refresh-token-expiry
Feature/128-downloads-manager-wifi-only
```

---

## Create a branch

```bash
git checkout develop
git pull origin develop
git checkout -b Feature/123-player-offline-downloads
git branch  # should show * Feature/123-player-offline-downloads
```

---

## Sync with develop

```bash
git checkout develop
git pull origin develop
git checkout Feature/123-player-offline-downloads
git merge develop
```

Or with rebase:

```bash
git checkout Feature/123-player-offline-downloads
git rebase develop
```

---

## After the merge

```bash
git checkout develop
git pull origin develop
git branch -d Feature/123-player-offline-downloads
git push origin --delete Feature/123-player-offline-downloads
```

---

## Automatic validation

Same regex as dh-vimax, `^(Feature|Fix|Refactor|Docs)/[0-9]+-[a-z0-9-]+$`:

| Where | File | When it validates |
| ----- | ---- | ----------------- |
| Remote (GitHub) | `.github/workflows/branch-lint.yml` | On every `create`/`push`/`pull_request` |
| Remote (GitHub) | `.github/workflows/commitlint.yml` | When opening/updating a PR (also validates branch↔commit correlation) |

```bash
^(Feature|Fix|Refactor|Docs)/[0-9]+-[a-z0-9-]+$
# Valid:   Feature/123-player-offline
# Invalid: feature/123-player (lowercase type), Feature/player (missing 123), Feature/#123-player (with #)
```

Exempt: `main`, `develop`, `release/*`, `hotfix/*`.

Rename without losing commits: `git branch -m Old New && git push -u origin New && git push origin --delete Old` (if a PR already exists, open a new one).

---

## Protected branches

| Branch | Protection |
| ------ | ---------- |
| `develop` | PR + at least 1 approval |
| `main` | PR from `develop` + 2 approvals |
| `release/*` | Hotfix only + 2 approvals |

---

## Common mistakes

| Mistake | Fix |
| ------- | --- |
| Creating branch from main | `git checkout -b Feature/123-desc develop` |
| Forgetting the issue number | Rename: `git branch -m Feature/desc Feature/123-desc` |
| Conflict with develop | Merge or rebase develop first |
| Push without upstream | `git push -u origin Feature/123-desc` |
