---
name: java-dev-workflow
description: >
  Development workflow orchestrator for Java + Spring Boot projects. Use for ANY coding task
  in a Java/Spring Boot codebase that produces or modifies source files: implementing features
  with TDD, fixing bugs, refactoring, creating models, services, controllers, repositories,
  or any work that results in file changes. Integrates the TDD cycle (RED/GREEN/TRIANGULATE/REFACTOR)
  as first-class milestones with atomic commits per phase. Activates automatically when the
  project is Java-based — takes precedence over the generic dev-workflow skill.
  Do NOT activate for purely exploratory or read-only tasks (explaining code, reviewing,
  answering questions).
---

# Java Dev Workflow Skill

Orchestrate Java/Spring Boot development tasks: plan upfront with TDD-aware milestones,
execute phase by phase, validate before each commit, commit atomically, report progress.

## Model

| Task | Model |
|---|---|
| Planning, RED, GREEN, TRIANGULATE, complex REFACTOR | `claude-sonnet-4-5` |
| Assessment, mechanical REFACTOR, commit generation | `claude-haiku-4-5-20251001` |

---

## Step 0 — Read project context

Silently gather before planning:
- Spring Boot version (from `pom.xml` or `build.gradle`) — required for correct imports
- Build tool: Maven or Gradle
- Package structure (`src/main/java/...`, `src/test/java/...`)
- Hexagonal layers present (domain, application, infrastructure)

Do not ask the user — infer from project files.
If Spring Boot version cannot be determined — ask before proceeding.

---

## Step 1 — Build and present the milestone plan

Analyse the full task and produce a numbered milestone plan **before writing any code**.

### Artifact type → commit mapping

| Artifact | Commit scope | Commit type | TDD phases |
|---|---|---|---|
| Domain class / aggregate root with logic | `domain` | `feat` | RED → GREEN → TRIANGULATE → REFACTOR |
| Application service / use case | `service` | `feat` | RED → GREEN → TRIANGULATE → REFACTOR |
| Static mapper / `@UtilityClass` | `mapper` | `feat` | RED → GREEN → TRIANGULATE → REFACTOR |
| REST controller / API handler | `controller` | `feat` | RED → GREEN → TRIANGULATE → REFACTOR |
| Repository adapter | `repository` | `feat` | RED → GREEN → TRIANGULATE → REFACTOR |
| Data model / entity / Flyway migration | `model` | `feat` | — (no TDD cycle) |
| Bug fix in existing class | `<scope of fixed class>` | `fix` | RED (reproduce) → GREEN (fix) → REFACTOR |
| Refactor of existing class | `<scope of refactored class>` | `refactor` | REFACTOR only |
| Configuration / infrastructure file | `config` | `chore` | — (no TDD cycle) |
| Build / dependency change | `build` | `build` | — (no TDD cycle) |
| Documentation | `docs` | `docs` | — (no TDD cycle) |

**Each TDD phase is a separate milestone and a separate commit.**

### Rules for building the plan

- One milestone = one TDD phase for one artifact, or one complete non-TDD artifact
- Order by dependency: model → domain → service → mapper → controller → repository
- For bug fixes: RED (failing test reproducing the bug) is always the first milestone
- Never group two artifacts or two TDD phases into one milestone

Present the plan and **wait for user confirmation**:

```
📋 Milestone plan — <task name>
──────────────────────────────────────────────────
  1. [test(service)]     RED          — failing test for OrderService.calculate()
  2. [feat(service)]     GREEN        — minimal implementation to pass the test
  3. [test(service)]     TRIANGULATE  — edge cases and exception scenarios
  4. [refactor(service)] REFACTOR     — extract constants, rename for clarity
  ...
──────────────────────────────────────────────────
Proceed? (or tell me what to adjust)
```

---

## Step 2 — Execute each milestone

### 2a — Implement

Produce only what the current phase requires:

| Phase | What to produce |
|---|---|
| **RED** | One failing `@Test` — no production code. One behaviour per test. |
| **GREEN** | Minimum production code to pass the RED test — hardcoding is valid for the first test. No extra logic. |
| **TRIANGULATE** | Additional tests: different inputs, boundaries, null/error cases — enough to break any hardcoded value and force real logic. |
| **REFACTOR** | Clean up only — no behaviour change. Extract duplicated setup, replace magic literals, rename for clarity. Output changed lines + explanation only. |
| **Non-TDD artifact** | Full implementation directly. |

TDD Three Laws — enforce during RED and GREEN:
1. No production code until a failing test exists
2. No more test than necessary to fail
3. No more code than necessary to pass

### 2b — Validate

| Phase | Maven | Gradle | Expected result |
|---|---|---|---|
| RED | `mvn test -Dtest=<TestClass> -q` | `./gradlew test --tests <TestClass> -q` | **FAIL** — test must fail |
| GREEN / TRIANGULATE | `mvn test -Dtest=<TestClass> -q` | `./gradlew test --tests <TestClass> -q` | **PASS** |
| Non-test artifact | `mvn compile -q` | `./gradlew compileJava -q` | **PASS** |

- RED must fail — if it passes, the test is wrong. Stop and fix before committing.
- GREEN / TRIANGULATE must pass — fix implementation before committing.
- Non-TDD artifact must compile — fix before committing.

### 2c — Commit

Stage **only the files produced in this milestone** — never `git add .`

```bash
git add <files produced in this milestone>
git diff --cached --stat   # confirm only expected files are staged
```

Generate the commit message from the staged diff following Conventional Commits:

**Subject line** — use the scope and type already assigned in the plan:
- Format: `<type>(<scope>): <short description>`
- Imperative mood, English, no period, max 72 characters
- Validate length — if over 72 chars, regenerate before proceeding

**Body** — include when the diff has meaningful logic changes:
- Blank line after subject
- Explain *what* and *why*, not *how*
- Wrap at 72 characters per line

**Footer** — include only when applicable:
- `BREAKING CHANGE: <description>` if the change breaks backward compatibility
- `Closes #<issue>` / `Refs #<issue>` if an issue number is visible in the diff or branch name

Execute:
```bash
git commit -m "<subject>" -m "<body if present>" -m "<footer if present>"
```

Use separate `-m` flags for subject, body, and footer — never concatenate into one `-m` string.

### 2d — Report progress

```
✅ [<N>/<total>] <commit subject>
```

Move immediately to the next milestone.

---

## Step 3 — End of task summary

```
🏁 Done — <N> commits
───────────────────────────────
<hash>  <subject>
<hash>  <subject>
...
```

Obtain with `git log --oneline -<N>`.

---

## Constraints — never violate these

- Never commit without passing validation first
- Never run `git add .` — stage only files of the current milestone
- Never batch two milestones into one commit
- Never start the next milestone before the current one is committed
- RED phase test must fail before committing — a passing RED is a design error, not a success
- For bug fixes: the first milestone is always RED — a test reproducing the bug; never fix before that test exists
- Never write production code before a RED test exists for that artifact
- If a milestone produces no file changes (e.g. REFACTOR not needed), skip its commit and note it in the summary
- If mid-task a new requirement is discovered, reprint the updated plan before continuing
- If the user explicitly skips validation for a milestone, acknowledge and proceed — it is their choice
