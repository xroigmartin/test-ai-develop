---
name: git-conventional-commit
description: >
  Generates and optionally executes Git commits following the Conventional Commits standard.
  Use this skill whenever the user wants to commit changes, asks to "make a commit", "commit this",
  "generate a commit message", or mentions git commits in any form. Also triggers when the user
  says things like "save my changes", "push this" (if committing first is needed), or asks to
  "commit following the standard". Always use this skill before running any git commit command.
---

# Git Conventional Commit Skill

Generate a Conventional Commits-compliant message from staged changes, then execute the commit.

## Model

Use **claude-haiku-4-5** for this skill. The task is mechanical and fast — no need for a heavier model.

---

## Step 1 — Check for staged changes

```bash
git diff --cached --stat
```

- If output is empty → stop and tell the user: `"No staged changes found. Run \`git add\` first."`
- If output has changes → proceed.

---

## Step 2 — Warn about unstaged changes

```bash
git diff --stat
```

If the output is **not empty**, stop and print:

> ⚠️ There are unstaged changes not included in this commit:
> `<list the files from the output>`
> Run `git add <file>` to include them, or run `git commit` explicitly if you only want to commit the staged changes.

---

## Step 3 — Read the staged diff

```bash
git diff --cached
```

Keep the full diff in context for message generation.

---

## Step 4 — Generate the commit message

Use the diff to produce a message following this format:

```
<type>[optional scope]: <short description>

[optional body]

[optional footer]
```

### Rules

**Subject line**
- Language: **English always**
- Max 72 characters
- Imperative mood ("add", "fix", "remove" — not "added", "fixes")
- No period at the end
- `type` must be one of: `feat`, `fix`, `docs`, `style`, `refactor`, `perf`, `test`, `build`, `ci`, `chore`, `revert`
- `scope` is optional — use only if the change is clearly scoped to one module/area

**Body** (include when the diff has meaningful logic changes)
- Blank line after subject
- Explain *what* and *why*, not *how*
- Wrap at 72 characters per line

**Footer** (include only when applicable)
- `BREAKING CHANGE: <description>` — if the change breaks backward compatibility
- `Closes #<issue>` / `Refs #<issue>` — if issue references are visible in the diff or branch name

### Type selection guide

| Diff signals | Type |
|---|---|
| New feature / endpoint / UI | `feat` |
| Bug fix | `fix` |
| Only comments / docs / README | `docs` |
| Formatting, whitespace, no logic change | `style` |
| Restructuring without behavior change | `refactor` |
| Performance improvement | `perf` |
| Test files only | `test` |
| Build scripts, deps, config | `build` |
| CI pipeline files | `ci` |
| Maintenance, tooling, cleanup | `chore` |
| Reverts a previous commit | `revert` |

---

## Step 5 — Execute the commit

Run:

```bash
git commit -m "<subject>" -m "<body if present>" -m "<footer if present>"
```

Use separate `-m` flags for subject, body, and footer. Never concatenate them into one `-m` string.

After a successful commit, print:
> ✅ Committed: `<subject line>`

On failure, print the git error verbatim and stop.

---

## Constraints

- Never run `git add` — only work with already-staged changes.
- Never modify the diff or working tree.
- Never generate more than one commit message per invocation.
- Never invent issue numbers or scope names not visible in the diff or branch name.
- If the diff contains changes across clearly unrelated concerns, warn the user:
  > "This diff touches unrelated areas. Consider splitting into separate commits for a cleaner history."
  Then generate a message for the dominant change and stop.