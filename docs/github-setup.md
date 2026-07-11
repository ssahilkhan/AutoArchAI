# GitHub Setup Guide

**AutoArchAI currently has no remote repository configured.**

This document explains how to connect the local repository to GitHub and push all branches and tags.

---

## Step 1: Create a GitHub Repository

1. Go to https://github.com/new
2. Repository name: `AutoArchAI`
3. Description: `Intelligent Software Architecture Recommendation System using Hybrid AI and Rule-Based Reasoning`
4. Visibility: Private (recommended for research) or Public
5. Do **NOT** initialize with README, .gitignore, or license (already exist locally)
6. Click "Create repository"

## Step 2: Add Remote

```bash
cd D:\Projects\AI-ML\AutoArchAI
git remote add origin https://github.com/<YOUR-USERNAME>/AutoArchAI.git
```

Verify:
```bash
git remote -v
```

Expected output:
```
origin  https://github.com/<YOUR-USERNAME>/AutoArchAI.git (fetch)
origin  https://github.com/<YOUR-USERNAME>/AutoArchAI.git (push)
```

## Step 3: Push Branch

```bash
git push -u origin main
```

## Step 4: Push Tags

```bash
git push origin --tags
```

This pushes all existing tags: `v1.0.0`, `v3.0.0`, `v4.0.0`, `v5.0.0` (and any created after).

## Step 5: Create GitHub Releases

For each tag, create a release on GitHub:

```bash
# Using GitHub CLI (recommended)
gh release create v5.0.0 --title "v5.0.0 — ESADE" --notes-file docs/releases/v5.0.0.md
gh release create v4.0.0 --title "v4.0.0 — HRRE" --notes-file docs/releases/v4.0.0.md
gh release create v3.0.0 --title "v3.0.0 — RIM" --notes-file docs/releases/v3.0.0.md
gh release create v1.0.0 --title "v1.0.0 — Auth & Workspace" --notes-file docs/releases/v1.0.0.md
```

Or manually via GitHub UI:
1. Go to repository → Releases → "Create a new release"
2. Choose tag
3. Release title: version name
4. Description: paste from `docs/releases/v<N>.md`

## Step 6: Configure Branch Protection (Optional)

Recommended settings for `main`:
- Require pull request reviews before merging
- Require status checks to pass before merging
- Require branches to be up to date before merging
- Do not allow force pushes
- Do not allow deletions

---

## Quick Reference

| Command | Purpose |
|---------|---------|
| `git remote add origin <URL>` | Connect to GitHub |
| `git push -u origin main` | Push main branch |
| `git push origin --tags` | Push all tags |
| `gh release create <tag>` | Create GitHub release |
| `git pull origin main` | Pull latest changes |

---

*Configure the remote before starting Version 6 development.*
