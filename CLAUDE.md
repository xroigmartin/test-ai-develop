# Todo API — Agent Guidelines

## How to Use This Guide

- Start here for all development norms on this project.
- Skills are loaded on-demand: read the corresponding SKILL.md **before** generating or modifying any code.
- Skill rules override any general knowledge Claude has about Java, Spring Boot, or TDD.

---

## Available Skills

| Skill | Description | Path |
|-------|-------------|------|
| `java-dev-workflow` | Development orchestrator for Java/Spring Boot: milestone planning, TDD cycle (RED/GREEN/TRIANGULATE/REFACTOR), validation, and conventional commits | [SKILL.md](.claude/skills/java-dev-workflow/SKILL.md) |
| `tdd-java` | TDD cycle (Red-Green-Refactor), JUnit Jupiter, Mockito, AssertJ for Spring Boot | [SKILL.md](.claude/skills/tdd-java/SKILL.md) |
| `git-conventional-commit` | Git commits following the Conventional Commits standard | [SKILL.md](.claude/skills/git-conventional-commit/SKILL.md) |

---

## Auto-invoke Skills

When performing any of these actions, ALWAYS read the corresponding skill FIRST:

| Action | Skill |
|--------|-------|
| Implementing a new feature or requirement | `java-dev-workflow` |
| Implementing a user story | `java-dev-workflow` |
| Fixing a bug | `java-dev-workflow` |
| Writing a unit test for any class | `java-dev-workflow` |
| Adding a new method to an existing class | `java-dev-workflow` |
| Refactoring an existing class | `java-dev-workflow` |
| Reproducing a bug with a test | `java-dev-workflow` |
| Applying TDD to any Java class | `java-dev-workflow` |
| Committing changes | `git-conventional-commit` |
| Generating a commit message | `git-conventional-commit` |
| Saving changes to git | `git-conventional-commit` |

---

## Project Overview

Todo API is a REST API for managing tasks built with Java 21, Spring Boot 4.x and Hexagonal Architecture (Ports & Adapters) + DDD.

| Component | Location | Tech Stack |
|-----------|----------|------------|
| Production code | `src/main/java/` | Java 21, Spring Boot 4.x, Spring Data JPA, Lombok, Flyway, PostgreSQL |
| Tests | `src/test/java/` | JUnit Jupiter, Mockito, AssertJ |
| DB migrations | `src/main/resources/db/migration/` | Flyway (`V{version}__{description}.sql`) |

---

## Dependency Policy

Never add, suggest, or generate dependency declarations (`pom.xml`, `build.gradle`, etc.).
All required dependencies must already exist in the project.
Before generating any code that requires a dependency, verify it is present.
If a required dependency is missing — STOP and notify the user with the exact dependency name.
Do not generate any code until the user confirms the dependency has been added.

---

## Architecture — Hexagonal (Ports & Adapters) + DDD

### DDD Building Blocks

| Building Block | Description |
|----------------|-------------|
| **Entity** | Object with identity (`Todo` with `TodoId` as Value Object) |
| **Value Object** | Immutable, identity-less, compared by value — always a `record` |
| **Aggregate** | `Todo` is the aggregate root — defines consistency boundaries |
| **Domain Event** | Published on state change (`TodoCreated`, `TodoCompleted`) — always a `record` |
| **Repository** | Interface defined in domain, implementation in infrastructure |
| **Domain Service** | Logic that does not belong to a single entity |

### Dependency Rules — NEVER violate

- Domain has **zero dependencies** on Spring, JPA, or any framework
- Ports are interfaces defined in the domain
- Infrastructure depends on domain — never the reverse
- DTOs are `record` types in `infrastructure/web/dto/`
- JPA entities are separate classes in `infrastructure/persistence/entity/`

---

## Package Structure

```
com.tuempresa.todoapi/
├── domain/
│   ├── model/
│   │   ├── Todo.java                  # Aggregate root
│   │   ├── TodoId.java                # Value Object (record)
│   │   ├── TodoTitle.java             # Value Object (record)
│   │   └── event/
│   │       ├── TodoCreated.java       # Domain Event (record)
│   │       └── TodoCompleted.java     # Domain Event (record)
│   ├── port/
│   │   ├── in/                        # Use case interfaces
│   │   └── out/                       # Repository / external interfaces
│   └── service/                       # Domain services
├── application/
│   └── usecase/                       # Orchestration, domain event handling
├── infrastructure/
│   ├── persistence/
│   │   ├── entity/                    # JPA entities
│   │   └── mapper/                    # TodoPersistenceMapper
│   └── web/
│       ├── dto/                       # Request / Response records
│       └── mapper/                    # TodoWebMapper
└── config/
```

---

## Common Commands

```bash
# Run tests
mvn test

# Tests + static analysis
mvn verify

# Run application
mvn spring-boot:run
```