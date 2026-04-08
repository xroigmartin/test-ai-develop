---
name: tdd-java
description: >
  Use this skill for ANY task involving TDD (Test-Driven Development) with Java, JUnit Jupiter and Mockito
  in a Spring Boot project. Trigger on: "TDD", "test-driven", "write tests first",
  "red-green-refactor", "unit test from requirements", "implement with TDD", "create test for",
  "fix bug", "reproduce bug with test", combined with Java or Spring Boot context, or when the user
  provides a user story / requirement and wants tests generated before implementation.
  Also trigger when the user says "apply TDD to", "do TDD for", "test first for", or asks to
  develop or fix a Java class or method starting from tests.
  Do NOT use when the user only wants tests without following the Red-Green-Refactor cycle.
---

# TDD Java Skill — Spring Boot + JUnit Jupiter + Mockito

## Assumptions
- Project uses **Spring Boot 3 or 4** → `spring-boot-starter-test` is already present (includes JUnit Jupiter, Mockito, AssertJ). No dependency validation needed.
- JUnit Jupiter is the test module name across both JUnit 5.x (Spring Boot 3) and JUnit 6.x (Spring Boot 4) — imports and annotations are identical between versions.
- Default package: `com.example` — use unless the user specifies otherwise.
- Tests live in `src/test/java/com/example/`, production code in `src/main/java/com/example/`.

## Model Selection
- **Assessment + Red + Green + Triangulation phases**: `claude-sonnet-4-20250514`
- **Refactor phase only**: `claude-haiku-4-5-20251001`

---

## The Three Laws of TDD

1. **No production code** until you have a failing test
2. **No more test** than necessary to fail
3. **No more code** than necessary to pass

---

## Workflow — Follow this order STRICTLY

### Step 0: Assessment

Before writing any code, determine:

**A) Spring Boot version — read `pom.xml` or `build.gradle` and extract the Spring Boot version:**

| Version | `@WebMvcTest` import | `@DataJpaTest` import | Mock annotation |
|---|---|---|---|
| `3.x` | `org.springframework.boot.test.autoconfigure.web.servlet` | `org.springframework.boot.test.autoconfigure.orm.jpa` | `@MockBean` |
| `4.x` | `org.springframework.boot.webmvc.test.autoconfigure` | `org.springframework.boot.data.jpa.test.autoconfigure` | `@MockitoBean` |

Store the detected version and apply it consistently across all generated test classes.
If the version cannot be determined — ask the user before proceeding.

**B) Entry point:**
- New requirement / user story → proceed to Step 1
- Existing class with new behaviour → read existing tests, identify gaps, proceed to Step 1 for missing behaviours only
- Bug fix → write a test that reproduces the bug first; that failing test is your RED

**C) Layer detection — identify ALL classes involved in the requirement:**

| Stereotype / pattern | Layer | Test strategy |
|----------------------|-------|---------------|
| `@Service`, `@Component` | Application | Unit test — mock all collaborators. Read `references/templates-service.md` |
| Static mapper / `@UtilityClass` | Domain/Infra | Unit test — no mocks, field-by-field assertions. Read `references/templates-mapper.md` |
| `@RestController` | Infra/Web | `@WebMvcTest` + `MockMvc`. Read `references/templates-controller.md` |
| Repository adapter (implements port) | Infra/Persistence | `@DataJpaTest` + Testcontainers. Read `references/templates-repository.md` |
| Domain class / aggregate root with logic | Domain | Unit test — no mocks, test behaviour directly. Read `references/templates-service.md` |

**Generate tests for ALL identified layers.** Do not stop after the service layer.

---

### Step 1: RED — Write ONE Failing Test

Apply the correct test strategy for the current layer (from Step 0 table).
Load the corresponding reference template before writing any code.

Rules that apply to ALL layers:
- One `@Test` per behaviour (one logical assertion per test)
- Method name pattern: `should[ExpectedBehaviour]_when[Condition]()`
- Each `@Test` must have a `@DisplayName` in plain English
- Structure every test body with `// Given / // When / // Then` comments
- The test must fail before any production code is written
- Write ONE test. Do not write all tests at once.

---

### Step 2: GREEN — Minimal Implementation

Write the minimum code to make the test from Step 1 pass.

- Hardcoding a return value is valid for the first test
- No extra methods, no speculative logic
- Use **constructor injection** for all dependencies (no `@Autowired` on fields)
- Annotate with the appropriate Spring stereotype (`@Service`, `@Component`, etc.)

---

### Step 3: TRIANGULATE — Force Real Logic

Add tests with different inputs that break any hardcoded value:
- Different valid inputs producing different outputs
- Boundary values (zero, empty, max)
- Null / missing inputs → expect `IllegalArgumentException`
- Collaborator failure → expect the appropriate exception

After each new test return to Step 2 until all pass. Repeat until no hardcoding remains.

Mandatory minimum coverage per class before moving to Refactor:
- ≥1 happy path test
- ≥1 edge case (null, empty, boundary value)
- ≥1 exception/error case (`assertThatThrownBy`)

---

### Step 4: REFACTOR — Clean Up

All tests GREEN → improve without changing behaviour:
- Extract duplicated setup into `@BeforeEach`
- Replace magic literals with named constants
- Rename variables/methods for clarity
- Remove redundant comments

Output only changed lines + explanation. State explicitly if no refactor is needed.

---

### Step 5: Next Layer

Return to Step 0 and repeat for the next identified layer until all layers have tests.

---

## Coverage Rules

Coverage is a consequence of following the TDD cycle correctly, not a goal in itself.

**Must cover — contain business logic:**
- `@Service`, `@Component`, `@Repository` classes
- Domain classes / aggregate roots with logic
- Static mappers and `@UtilityClass` mappers
- `@RestController` endpoints
- Repository adapters

**Exclude — no business logic:**
- `*Application.java` — Spring Boot entry point
- `@Configuration` classes — bean wiring, no logic
- DTOs, Records, POJOs — data containers only
- Lombok-annotated classes (`@Data`, `@Builder`, `@Value`) — generated code
- Generated mapper implementations (`*MapperImpl`, `*$*`)
- Port interfaces / `*UseCase` interfaces — contracts with no logic
- `@ControllerAdvice` / `@ExceptionHandler` — cover with dedicated integration tests, not unit TDD cycle

---

## Anti-patterns — NEVER do these

| Wrong | Correct |
|-------|---------|
| Write production code before a failing test | Always start with a RED test |
| Write all tests at once before any code | Write ONE test, make it pass, then write the next |
| Hardcode forever without triangulating | Add tests with different inputs to force real logic |
| Stop after the service layer | Generate tests for ALL layers identified in Assessment |
| Test implementation details (field values, call counts as goal) | Test observable behaviour and outputs |
| `import org.junit.Test` (JUnit 4) | `import org.junit.jupiter.api.Test` |
| `MockitoAnnotations.openMocks(this)` in `@BeforeEach` | `@ExtendWith(MockitoExtension.class)` on the test class |
| `@Autowired` on fields in production class | Constructor injection |
| Multiple unrelated assertions in one `@Test` | One behaviour per `@Test` |
| Testing private methods directly | Test only public API |
| Mocking the SUT itself | Only mock collaborators |

---

## Output Format — Always deliver in this order

**New requirement:**
1. **Assessment** — layers identified, test strategy per layer, existing coverage noted
2. For each layer, in priority order (service → mapper → controller → repository):
   - **RED** — first test (full test class with path)
   - **GREEN** — minimal implementation (full production class with path)
   - **TRIANGULATE** — remaining tests (full test class)
   - **GREEN** — extended implementation (full production class)
   - **REFACTOR** — changed lines only, or explicit statement if not needed

**Bug fix:**
1. **Assessment** — existing tests reviewed, bug behaviour described, layer identified
2. **RED** — test that reproduces the bug (full test class or added test with path)
3. **GREEN** — fix applied (changed lines only in production class)
4. **REFACTOR** — if applicable

Full file path on every file. No partial snippets except in Refactor and bug-fix GREEN steps.

---

## Reference files — load before writing tests for each layer

- `references/templates-service.md` → `@Service`, `@Component`, domain classes, aggregate roots
- `references/templates-mapper.md` → static mappers, `@UtilityClass`
- `references/templates-controller.md` → `@RestController` with `@WebMvcTest` + `MockMvc`
- `references/templates-repository.md` → repository adapters with `@DataJpaTest`
- `references/mockito-patterns.md` → argument captors, spy, answer callbacks, ordered verification
- `references/parameterized-tests.md` → multiple input/output combinations
