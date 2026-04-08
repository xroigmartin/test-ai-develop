# Test Templates — Repository Adapter (Testcontainers + @DataJpaTest)

Use for: classes that implement a repository port and delegate to a Spring Data JPA repository.
Tests the persistence layer against the **real database engine** using Testcontainers.
Never use H2 — it is a different engine and masks real SQL behaviour.

---

## Breaking changes SB3 → SB4 — apply based on detected version

| Element | Spring Boot 3.x | Spring Boot 4.x |
|---|---|---|
| `@DataJpaTest` import | `org.springframework.boot.test.autoconfigure.orm.jpa` | `org.springframework.boot.data.jpa.test.autoconfigure` |
| `@AutoConfigureTestDatabase` import | `org.springframework.boot.test.autoconfigure.jdbc` | `org.springframework.boot.jdbc.test.autoconfigure` |
| Testcontainers JUnit artifact | `org.testcontainers:junit-jupiter` | `org.testcontainers:testcontainers-junit-jupiter` |
| Testcontainers DB artifact | `org.testcontainers:postgresql` | `org.testcontainers:testcontainers-postgresql` |

> Note: Testcontainers class imports (`@Testcontainers`, `@Container`, `PostgreSQLContainer`, etc.)
> remain in the same packages across versions — only the Maven artifact names change.

---

## ⚠️ Critical rule: NO @Nested inside @DataJpaTest

`@Nested` inside `@DataJpaTest` causes Spring Boot to treat each nested class as an independent
test with its own `ApplicationContext`. The `@DynamicPropertySource` of the parent is NOT
inherited → datasource initialisation fails.

**Rule:** Never use `@Nested` in repository adapter tests.
Use descriptive method names instead: `save_shouldPersistAndReturnDomainWithId()`

---

## Step 0: Detect dependencies and database engine

Before writing any code:

1. **Verify Testcontainers is present** in `pom.xml` or `build.gradle` — look for `org.testcontainers` dependencies.
   If Testcontainers is not present → **STOP and notify the user:**
   > "Testcontainers dependencies are missing from the project. Please add them before continuing."

2. **Identify the database engine** from the JDBC driver declared in the project:

| Driver found | Container to use |
|---|---|
| `postgresql` / `org.postgresql` | `PostgreSQLContainer` |
| `mysql-connector` / `com.mysql` | `MySQLContainer` |
| `mssql-jdbc` / `com.microsoft.sqlserver` | `MSSQLServerContainer` |
| `ojdbc` / `com.oracle.database` | `OracleContainer` |
| Driver not found or ambiguous | Ask the user which database engine the project uses |

---

## Container lifecycle strategy

**Shared container (default):** `static @Container` — starts once, reused across all test methods.
**Container per class:** only if the test requires schema migration or state that `@BeforeEach deleteAll()` cannot reset.

---

## Strategy selection — check Docker availability first

Before choosing the test strategy, verify that Docker is available in the environment:

```bash
docker info 2>/dev/null && echo "AVAILABLE" || echo "UNAVAILABLE"
```

| Docker available | Strategy | Output note required |
|---|---|---|
| ✅ Yes | `@DataJpaTest` + Testcontainers (primary) | None |
| ❌ No | Mockito unit test (fallback) | **Must state explicitly in output** |

**If Docker is unavailable**, generate a Mockito-based unit test for the adapter and include
this notice at the top of the output:

> ⚠️ **Fallback strategy:** Docker is not available in this environment. The repository adapter
> test has been generated using Mockito instead of Testcontainers. This test verifies delegation
> behaviour only — it does not validate real SQL queries or database constraints.
> Replace with the Testcontainers version when Docker is available.

---

## Imports — Spring Boot 3.x

```java
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import static org.assertj.core.api.Assertions.*;
```

## Imports — Spring Boot 4.x

```java
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import static org.assertj.core.api.Assertions.*;
```

---

## Template — single adapter test class

```java
package com.example;

@Testcontainers
@DataJpaTest
@Import([AdapterClass].class)
@DisplayName("[AdapterClass] tests")
class [AdapterClass]Test {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");
    // Replace with the container matching the detected engine

    @DynamicPropertySource
    static void configureDataSource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        // Required: override driver to avoid conflict with any TC JDBC URL driver in application.properties
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
    }

    @Autowired
    private [AdapterClass] sut;

    @Autowired
    private [SpringDataRepository] repository;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

    @Test
    @DisplayName("save should persist and return domain object with generated id")
    void save_shouldPersistAndReturnDomainWithId() {
        // Given
        var domain = new [Domain]("field-value");

        // When
        var result = sut.save(domain);

        // Then
        assertThat(result.getId()).isNotNull();
        assertThat(result.getFieldName()).isEqualTo("field-value");
        assertThat(repository.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("findById should return domain object when entity exists")
    void findById_shouldReturnDomain_whenExists() {
        // Given
        var saved = repository.save(buildEntity("field-value"));

        // When
        var result = sut.findById(saved.getId());

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getFieldName()).isEqualTo("field-value");
    }

    @Test
    @DisplayName("findById should return empty when entity does not exist")
    void findById_shouldReturnEmpty_whenNotFound() {
        // When
        var result = sut.findById(999L);

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("deleteById should remove entity when it exists")
    void deleteById_shouldRemoveEntity_whenExists() {
        // Given
        var saved = repository.save(buildEntity("field-value"));

        // When
        sut.deleteById(saved.getId());

        // Then
        assertThat(repository.findById(saved.getId())).isEmpty();
    }

    @Test
    @DisplayName("deleteById should throw when entity does not exist")
    void deleteById_shouldThrow_whenNotFound() {
        // When & Then
        assertThatThrownBy(() -> sut.deleteById(999L))
            .isInstanceOf([NotFoundException].class);
    }

    private [Entity] buildEntity(String fieldValue) {
        var entity = new [Entity]();
        entity.setFieldName(fieldValue);
        return entity;
    }
}
```

---

## Shared container base class (use when project has 2+ repository adapter tests)

```java
// src/test/java/com/example/PostgresTestBase.java
@Testcontainers
@DataJpaTest
public abstract class PostgresTestBase {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void configureDataSource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
    }
}

// Each adapter test extends the base — no container boilerplate repeated
@Import([AdapterClass].class)
@DisplayName("[AdapterClass] tests")
class [AdapterClass]Test extends PostgresTestBase {
    // tests here — flat structure, no @Nested
}
```

---

## Fallback template — Mockito (use ONLY when Docker is unavailable)

> ⚠️ This template verifies delegation behaviour only.
> It does not validate SQL queries, constraints, or real persistence.
> Replace with the Testcontainers version when Docker becomes available.

```java
package com.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import static org.assertj.core.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("[AdapterClass] tests (Mockito fallback — Docker unavailable)")
class [AdapterClass]Test {

    @Mock
    private [SpringDataRepository] repository;

    @InjectMocks
    private [AdapterClass] sut;

    @Test
    @DisplayName("save should delegate to repository and return mapped domain")
    void save_shouldDelegateToRepositoryAndReturnMappedDomain() {
        // Given
        var domain = new [Domain]("field-value");
        var entity = new [Entity]("field-value");
        var savedEntity = new [Entity](1L, "field-value");
        when(repository.save(any())).thenReturn(savedEntity);

        // When
        var result = sut.save(domain);

        // Then
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getFieldName()).isEqualTo("field-value");
        verify(repository).save(any());
    }

    @Test
    @DisplayName("findById should return mapped domain when entity exists")
    void findById_shouldReturnMappedDomain_whenExists() {
        // Given
        var entity = new [Entity](1L, "field-value");
        when(repository.findById(1L)).thenReturn(java.util.Optional.of(entity));

        // When
        var result = sut.findById(1L);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getFieldName()).isEqualTo("field-value");
    }

    @Test
    @DisplayName("findById should return empty when entity does not exist")
    void findById_shouldReturnEmpty_whenNotFound() {
        // Given
        when(repository.findById(anyLong())).thenReturn(java.util.Optional.empty());

        // When
        var result = sut.findById(999L);

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("deleteById should throw when entity does not exist")
    void deleteById_shouldThrow_whenNotFound() {
        // Given
        when(repository.existsById(anyLong())).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> sut.deleteById(999L))
            .isInstanceOf([NotFoundException].class);
    }
}
```
