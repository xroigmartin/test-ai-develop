package xroigmartin.test_ia_develop.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Todo aggregate root tests")
class TodoTest {

    @Nested
    @DisplayName("Constructor")
    class Constructor {

        @Test
        @DisplayName("should create pending todo with title and description when both provided")
        void shouldCreatePendingTodo_whenTitleAndDescriptionProvided() {
            // When
            var todo = new Todo("Comprar leche", "Sin lactosa");

            // Then
            assertThat(todo.getTitle()).isEqualTo("Comprar leche");
            assertThat(todo.getDescription()).isEqualTo("Sin lactosa");
            assertThat(todo.isCompleted()).isFalse();
            assertThat(todo.getCreatedAt()).isNotNull();
            assertThat(todo.getUpdatedAt()).isNotNull();
            assertThat(todo.getId()).isNull();
        }

        @Test
        @DisplayName("should create todo with null description when description is null")
        void shouldCreateTodo_whenDescriptionIsNull() {
            // When
            var todo = new Todo("Comprar leche", null);

            // Then
            assertThat(todo.getDescription()).isNull();
            assertThat(todo.isCompleted()).isFalse();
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
        }

        @Test
        @DisplayName("should throw TodoAlreadyCompletedException when already completed")
        void shouldThrow_whenAlreadyCompleted() {
            // Given
            var todo = new Todo("Comprar leche", null);
            todo.complete();

            // When / Then
            assertThatThrownBy(todo::complete)
                    .isInstanceOf(TodoAlreadyCompletedException.class)
                    .hasMessageContaining("already completed");
        }
    }

    @Nested
    @DisplayName("updateTitle()")
    class UpdateTitle {

        @Test
        @DisplayName("should update title when new title is provided")
        void shouldUpdateTitle_whenNewTitleProvided() {
            // Given
            var todo = new Todo("Título original", "desc");

            // When
            todo.updateTitle("Comprar pan");

            // Then
            assertThat(todo.getTitle()).isEqualTo("Comprar pan");
        }
    }

    @Nested
    @DisplayName("updateDescription()")
    class UpdateDescription {

        @Test
        @DisplayName("should update description when new description is provided")
        void shouldUpdateDescription_whenNewDescriptionProvided() {
            // Given
            var todo = new Todo("Título", "Descripción original");

            // When
            todo.updateDescription("Nueva descripción");

            // Then
            assertThat(todo.getDescription()).isEqualTo("Nueva descripción");
        }

        @Test
        @DisplayName("should set description to null when null is provided")
        void shouldSetDescriptionNull_whenNullProvided() {
            // Given
            var todo = new Todo("Título", "Descripción");

            // When
            todo.updateDescription(null);

            // Then
            assertThat(todo.getDescription()).isNull();
        }
    }
}
