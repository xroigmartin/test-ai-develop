# Test Templates — Repository Adapter (Testcontainers + @DataJpaTest)

Use for: classes that implement a repository port and delegate to a Spring Data JPA repository.
Tests the persistence layer against the **real database engine** using Testcontainers.
Never use H2 — it is a different engine and masks real SQL behaviour.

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

**Shared container (default — use this):** declare the container as `static` so it starts once
and is reused across all test methods and all test classes that inherit from the same base.
This is faster and mirrors a real CI environment.

**Container per class:** only if a test requires a completely clean database state that
`@BeforeEach deleteAll()` cannot guarantee (e.g. testing schema migrations).

---

```java
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer; // swap for detected engine
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import static org.assertj.core.api.Assertions.*;
```

---

## Template — shared container (default)

```java
package com.example;

@Testcontainers
@DataJpaTest
@Import([AdapterClass].class)
@DisplayName("[AdapterClass] tests")
class [AdapterClass]Test {

    // Static = shared across all test methods — starts once, reused for all tests
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");
    // Replace PostgreSQLContainer with the container matching the detected engine

    @DynamicPropertySource
    static void configureDataSource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private [AdapterClass] sut;  // System Under Test — the adapter

    @Autowired
    private [SpringDataRepository] repository;  // for fixture setup only

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

    @Nested
    @DisplayName("save()")
    class Save {

        @Test
        @DisplayName("should persist and return domain object with generated id")
        void shouldPersistAndReturnDomainWithId() {
            // Given
            var domain = new [Domain]("field-value");

            // When
            var result = sut.save(domain);

            // Then
            assertThat(result.getId()).isNotNull();
            assertThat(result.getFieldName()).isEqualTo("field-value");
            assertThat(repository.count()).isEqualTo(1);
        }
    }

    @Nested
    @DisplayName("findById()")
    class FindById {

        @Test
        @DisplayName("should return domain object when entity exists")
        void shouldReturnDomain_whenExists() {
            // Given
            var saved = repository.save(buildEntity("field-value"));

            // When
            var result = sut.findById(saved.getId());

            // Then
            assertThat(result).isPresent();
            assertThat(result.get().getFieldName()).isEqualTo("field-value");
        }

        @Test
        @DisplayName("should return empty when entity does not exist")
        void shouldReturnEmpty_whenNotFound() {
            // When
            var result = sut.findById(999L);

            // Then
            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("deleteById()")
    class DeleteById {

        @Test
        @DisplayName("should remove entity when it exists")
        void shouldRemoveEntity_whenExists() {
            // Given
            var saved = repository.save(buildEntity("field-value"));

            // When
            sut.deleteById(saved.getId());

            // Then
            assertThat(repository.findById(saved.getId())).isEmpty();
        }

        @Test
        @DisplayName("should throw when entity does not exist")
        void shouldThrow_whenNotFound() {
            // When & Then
            assertThatThrownBy(() -> sut.deleteById(999L))
                .isInstanceOf([NotFoundException].class);
        }
    }

    // Helper to build entities for fixtures
    private [Entity] buildEntity(String fieldValue) {
        var entity = new [Entity]();
        entity.setFieldName(fieldValue);
        return entity;
    }
}
```

---

## Shared container across multiple test classes (recommended for large projects)

Create a base class that holds the container — all repository test classes extend it:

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
    }
}

// Each adapter test simply extends the base — no container boilerplate repeated
@Import([AdapterClass].class)
@DisplayName("[AdapterClass] tests")
class [AdapterClass]Test extends PostgresTestBase {
    // tests here
}
```

Use the base class pattern when the project has two or more repository adapter tests.
