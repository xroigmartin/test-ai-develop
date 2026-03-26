# Test Templates — Mapper / @UtilityClass

Use for: static mapper classes, `@UtilityClass`, classes with pure transformation logic and no dependencies.

## Key rules
- NO mocks — mappers have no collaborators
- NO `@ExtendWith(MockitoExtension.class)` — not needed
- Assert every field individually to catch missing or swapped mappings
- Test both mapping directions if the mapper has `toDomain` and `toEntity`

## Imports

```java
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import static org.assertj.core.api.Assertions.*;
```

## Template

```java
package com.example;

@DisplayName("[MapperName] tests")
class [MapperName]Test {

    @Nested
    @DisplayName("toDomain()")
    class ToDomain {

        @Test
        @DisplayName("should map all fields correctly from entity to domain")
        void shouldMapAllFields_fromEntityToDomain() {
            // Given — build source object with known values
            var entity = new [Entity]();
            entity.setId(1L);
            entity.setName("test-name");
            // set all fields

            // When
            var result = [MapperName].toDomain(entity);

            // Then — assert every field, never use isEqualTo on the whole object
            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getName()).isEqualTo("test-name");
            // assert all fields
        }

        @Test
        @DisplayName("should throw when entity is null")
        void shouldThrow_whenEntityIsNull() {
            assertThatThrownBy(() -> [MapperName].toDomain(null))
                .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("toEntity()")
    class ToEntity {

        @Test
        @DisplayName("should map all fields correctly from domain to entity")
        void shouldMapAllFields_fromDomainToEntity() {
            // Given
            var domain = new [Domain]([args]);

            // When
            var result = [MapperName].toEntity(domain);

            // Then
            assertThat(result.getId()).isEqualTo(domain.getId());
            assertThat(result.getName()).isEqualTo(domain.getName());
        }
    }

    @Nested
    @DisplayName("toResponse()")
    class ToResponse {

        @Test
        @DisplayName("should map all fields correctly from domain to response")
        void shouldMapAllFields_fromDomainToResponse() {
            // Given
            var domain = new [Domain]([args]);

            // When
            var result = [MapperName].toResponse(domain);

            // Then
            assertThat(result.id()).isEqualTo(domain.getId());
            assertThat(result.name()).isEqualTo(domain.getName());
        }
    }
}
```
