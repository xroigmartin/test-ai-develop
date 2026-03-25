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
  Do NOT use for integration tests, Cucumber/BDD scenarios, or when the user only wants tests
  without following the Red-Green-Refactor cycle.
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

## Imports Reference (use EXACTLY these)

### JUnit 5
```java
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
```

### Mockito
```java
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
```

### AssertJ
```java
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
```

---

## Workflow — Follow this order STRICTLY

### Step 0: Assessment

Before writing any code, identify the entry point:

**New requirement / user story**
- No existing class → proceed to Step 1 (RED)

**Existing class — new behaviour**
- Read the existing test class if present
- Identify which behaviours are already covered
- Proceed to Step 1 (RED) only for the missing behaviours

**Bug fix**
- Read the existing test class if present
- Write a test that **reproduces the bug** → it must FAIL before any fix is applied
- The failing test is your RED — proceed to Step 2 (GREEN) to fix

### Step 1: RED — Write ONE Failing Test

Write a single test for the next behaviour. Rules:
- One `@Test` per behaviour (one logical assertion per test)
- Method name pattern: `should[ExpectedBehaviour]_when[Condition]()`
- Use `@Nested` to group: happy path / edge cases / error cases
- Mock ALL external collaborators with `@Mock` + `@InjectMocks`
- Annotate the test class with `@ExtendWith(MockitoExtension.class)` — no `@BeforeEach` needed for mock initialisation
- Each `@Test` must have a `@DisplayName` in plain English
- The test must reference the production class — if it does not exist yet it will fail to compile (RED). If the class exists, the test must fail at runtime.

Write ONE test. Do not write all tests at once before any code.

### Step 2: GREEN — Minimal Implementation

Write the minimum code to make the test from Step 1 pass. Rules:
- Hardcoding a return value is valid for the first test
- No extra methods, no speculative logic
- Use **constructor injection** for all dependencies (no `@Autowired` on fields)
- Annotate the class with the appropriate Spring stereotype (`@Service`, `@Component`, etc.) if it has a clear role

### Step 3: TRIANGULATE — Force Real Logic

One test allows faking. Multiple tests with different inputs force real implementation.

Add tests that break the hardcoded value from Step 2:
- Different valid inputs that produce different outputs
- Boundary values (zero, empty, max)
- Null / missing inputs → expect `IllegalArgumentException`
- Collaborator failure → expect the appropriate exception

After each new test: return to Step 2 (GREEN) and extend the implementation until all tests pass. Repeat until the implementation is complete and no hardcoding remains.

Mandatory minimum coverage before moving to Refactor:
- ≥1 happy path test
- ≥1 edge case (null, empty, boundary value)
- ≥1 exception/error case (`assertThatThrownBy`)

### Step 4: REFACTOR — Clean Up

All tests are GREEN → improve code quality without changing behaviour.

Apply only:
- Extract duplicated setup into `@BeforeEach`
- Replace magic literals with named constants
- Rename variables/methods for clarity
- Remove redundant comments

Output only the changed lines with a brief explanation. If no refactor is needed, state it explicitly.
Run all tests mentally after each change — they must stay GREEN.

---

## Test Class Template

```java
package com.example;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import static org.assertj.core.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("[ClassName] unit tests")
class [ClassName]Test {

    @Mock
    private [Dependency] dependency;

    @InjectMocks
    private [ClassName] sut;

    @Nested
    @DisplayName("Happy path")
    class HappyPath {

        @Test
        @DisplayName("should [expected result] when [valid input]")
        void should[ExpectedResult]_when[ValidInput]() {
            // Arrange
            when(dependency.method(any())).thenReturn(value);

            // Act
            var result = sut.method(input);

            // Assert
            assertThat(result).isEqualTo(expected);
            verify(dependency).method(any());
        }
    }

    @Nested
    @DisplayName("Edge cases")
    class EdgeCases {

        @Test
        @DisplayName("should throw when input is null")
        void shouldThrow_whenInputIsNull() {
            assertThatThrownBy(() -> sut.method(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("expected fragment");
        }
    }

    @Nested
    @DisplayName("Error cases")
    class ErrorCases {

        @Test
        @DisplayName("should throw [Exception] when [collaborator fails]")
        void shouldThrow[Exception]_when[CollaboratorFails]() {
            when(dependency.method(any())).thenThrow(new RuntimeException("error"));

            assertThatThrownBy(() -> sut.method(input))
                .isInstanceOf([ExpectedException].class);
        }
    }
}
```

---

## Anti-patterns — NEVER do these

| Wrong | Correct |
|-------|---------|
| Write production code before a failing test | Always start with a RED test |
| Write all tests at once before any code | Write ONE test, make it pass, then write the next |
| Hardcode forever without triangulating | Add tests with different inputs to force real logic |
| Test implementation details (field values, call counts as goal) | Test observable behaviour and outputs |
| `import org.junit.Test` (JUnit 4) | `import org.junit.jupiter.api.Test` |
| `MockitoAnnotations.openMocks(this)` in `@BeforeEach` | `@ExtendWith(MockitoExtension.class)` on the test class |
| `@Autowired` on fields in production class | Constructor injection |
| Multiple unrelated assertions in one `@Test` | One behaviour per `@Test` |
| Testing private methods directly | Test only public API |
| Mocking the SUT itself | Only mock collaborators |

---

## Coverage Rules

Coverage is a consequence of following the TDD cycle correctly, not a goal in itself. Apply these rules when generating tests.

**Must cover — contain business logic:**
- `@Service`, `@Component`, `@Repository` classes
- Domain classes with logic (`validate()`, `calculate()`, business rules)
- Custom exceptions with logic in the constructor

**Exclude — no business logic, inclusion distorts the real coverage picture:**
- `*Application.java` — Spring Boot entry point
- `@Configuration` classes — bean wiring, no logic
- DTOs, Records, POJOs — data containers only
- Lombok-annotated classes (`@Data`, `@Builder`, `@Value`) — generated code
- Generated mapper implementations (`*MapperImpl`, `*$*`)
- `@ControllerAdvice` / `@ExceptionHandler` — better covered by integration tests

---

## Output Format — Always deliver in this order

**New requirement:**
1. **Assessment** — entry point identified, existing coverage noted if applicable
2. **RED** — first test (full test class with path)
3. **GREEN** — minimal implementation (full production class with path)
4. **TRIANGULATE** — remaining tests added to the test class (full file)
5. **GREEN** — implementation extended to pass all triangulation tests (full file)
6. **REFACTOR** — changed lines only + explanation, or explicit statement that no refactor is needed

**Bug fix:**
1. **Assessment** — existing tests reviewed, bug behaviour described
2. **RED** — test that reproduces the bug (full test class or added test with path)
3. **GREEN** — fix applied (changed lines only in production class)
4. **REFACTOR** — if applicable

Full file path on every file. No partial snippets except in Refactor and bug-fix GREEN steps.

---

## Load reference files when needed
- `references/mockito-patterns.md` → complex mocking: argument captors, spy, answer callbacks, ordered verification
- `references/parameterized-tests.md` → requirement has multiple input/output combinations
