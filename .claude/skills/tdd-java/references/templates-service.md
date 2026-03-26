# Test Templates — Service / Component / Domain

Use for: `@Service`, `@Component`, domain classes, aggregate roots with business logic.

## Imports

```java
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import static org.assertj.core.api.Assertions.*;
```

## Template

```java
package com.example;

@ExtendWith(MockitoExtension.class)
@DisplayName("[ClassName] unit tests")
class [ClassName]Test {

    @Mock
    private [Dependency] dependency;  // one @Mock per collaborator

    @InjectMocks
    private [ClassName] sut;

    @Nested
    @DisplayName("Happy path")
    class HappyPath {

        @Test
        @DisplayName("should [expected result] when [valid input]")
        void should[ExpectedResult]_when[ValidInput]() {
            // Given
            when(dependency.method(any())).thenReturn(value);

            // When
            var result = sut.method(input);

            // Then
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
        @DisplayName("should throw [Exception] when collaborator fails")
        void shouldThrow_whenCollaboratorFails() {
            when(dependency.method(any())).thenThrow(new RuntimeException("error"));

            assertThatThrownBy(() -> sut.method(input))
                .isInstanceOf([ExpectedException].class);
        }
    }
}
```

## Domain class / aggregate root (no collaborators)

When testing a domain class directly (no dependencies to mock), drop `@ExtendWith` and `@Mock`:

```java
@DisplayName("Todo aggregate root tests")
class TodoTest {

    @Nested
    @DisplayName("complete()")
    class Complete {

        @Test
        @DisplayName("should mark todo as completed when pending")
        void shouldMarkAsCompleted_whenPending() {
            var todo = new Todo("Buy milk");

            todo.complete();

            assertThat(todo.isCompleted()).isTrue();
        }

        @Test
        @DisplayName("should throw when already completed")
        void shouldThrow_whenAlreadyCompleted() {
            var todo = new Todo("Buy milk");
            todo.complete();

            assertThatThrownBy(todo::complete)
                .isInstanceOf(TodoAlreadyCompletedException.class);
        }
    }
}
```
