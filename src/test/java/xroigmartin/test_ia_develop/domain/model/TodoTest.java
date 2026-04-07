package xroigmartin.test_ia_develop.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import xroigmartin.test_ia_develop.domain.exception.TodoAlreadyCompletedException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Todo aggregate root tests")
class TodoTest {

    @Nested
    @DisplayName("constructor")
    class Constructor {

        @Test
        @DisplayName("should create todo with title and description when valid")
        void shouldCreateTodo_whenTitleAndDescriptionAreValid() {
            // When
            var todo = new Todo("Comprar leche", "Sin lactosa");

            // Then
            assertThat(todo.getTitle()).isEqualTo("Comprar leche");
            assertThat(todo.getDescription()).isEqualTo("Sin lactosa");
            assertThat(todo.isCompleted()).isFalse();
            assertThat(todo.getCreatedAt()).isNotNull();
            assertThat(todo.getUpdatedAt()).isNotNull();
        }

        @Test
        @DisplayName("should create todo with null description when description is optional")
        void shouldCreateTodo_whenDescriptionIsNull() {
            // When
            var todo = new Todo("Comprar leche", null);

            // Then
            assertThat(todo.getTitle()).isEqualTo("Comprar leche");
            assertThat(todo.getDescription()).isNull();
        }

        @Test
        @DisplayName("should throw when title is null")
        void shouldThrow_whenTitleIsNull() {
            assertThatThrownBy(() -> new Todo(null, "desc"))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("title");
        }

        @Test
        @DisplayName("should throw when title is blank")
        void shouldThrow_whenTitleIsBlank() {
            assertThatThrownBy(() -> new Todo("  ", "desc"))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("title");
        }
    }

    @Nested
    @DisplayName("complete()")
    class Complete {

        @Test
        @DisplayName("should mark todo as completed when pending")
        void shouldMarkAsCompleted_whenPending() {
            // Given
            var todo = new Todo("Comprar leche", null);

            // When
            todo.complete();

            // Then
            assertThat(todo.isCompleted()).isTrue();
            assertThat(todo.getUpdatedAt()).isNotNull();
        }

        @Test
        @DisplayName("should throw TodoAlreadyCompletedException when already completed")
        void shouldThrow_whenAlreadyCompleted() {
            // Given
            var todo = new Todo("Comprar leche", null);
            todo.complete();

            // When & Then
            assertThatThrownBy(todo::complete)
                    .isInstanceOf(TodoAlreadyCompletedException.class);
        }
    }

    @Nested
    @DisplayName("update()")
    class Update {

        @Test
        @DisplayName("should update title and description when valid")
        void shouldUpdateTitleAndDescription_whenValid() {
            // Given
            var todo = new Todo("Título viejo", "Descripción vieja");

            // When
            todo.update("Comprar pan", "Integral");

            // Then
            assertThat(todo.getTitle()).isEqualTo("Comprar pan");
            assertThat(todo.getDescription()).isEqualTo("Integral");
        }

        @Test
        @DisplayName("should throw when new title is null")
        void shouldThrow_whenNewTitleIsNull() {
            // Given
            var todo = new Todo("Título viejo", null);

            // When & Then
            assertThatThrownBy(() -> todo.update(null, "desc"))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("title");
        }
    }
}
