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
        @DisplayName("should create todo with pending status and given title and description")
        void shouldCreateTodo_withPendingStatusAndGivenFields() {
            // When
            var todo = new Todo("Buy milk", "Lactose-free");

            // Then
            assertThat(todo.getTitle()).isEqualTo("Buy milk");
            assertThat(todo.getDescription()).isEqualTo("Lactose-free");
            assertThat(todo.isCompleted()).isFalse();
            assertThat(todo.getCreatedAt()).isNotNull();
            assertThat(todo.getUpdatedAt()).isNotNull();
            assertThat(todo.getId()).isNull();
        }

        @Test
        @DisplayName("should create todo with null description")
        void shouldCreateTodo_withNullDescription() {
            // When
            var todo = new Todo("Buy bread", null);

            // Then
            assertThat(todo.getDescription()).isNull();
        }
    }

    @Nested
    @DisplayName("complete()")
    class Complete {

        @Test
        @DisplayName("should mark todo as completed when pending")
        void shouldMarkAsCompleted_whenPending() {
            // Given
            var todo = new Todo("Buy milk", null);

            // When
            todo.complete();

            // Then
            assertThat(todo.isCompleted()).isTrue();
        }

        @Test
        @DisplayName("should update updatedAt when completed")
        void shouldUpdateUpdatedAt_whenCompleted() {
            // Given
            var todo = new Todo("Buy milk", null);
            var before = todo.getUpdatedAt();

            // When
            todo.complete();

            // Then
            assertThat(todo.getUpdatedAt()).isAfterOrEqualTo(before);
        }

        @Test
        @DisplayName("should throw TodoAlreadyCompletedException when already completed")
        void shouldThrow_whenAlreadyCompleted() {
            // Given
            var todo = new Todo("Buy milk", null);
            todo.complete();

            // When & Then
            assertThatThrownBy(todo::complete)
                    .isInstanceOf(TodoAlreadyCompletedException.class)
                    .hasMessageContaining("already completed");
        }
    }

    @Nested
    @DisplayName("update()")
    class Update {

        @Test
        @DisplayName("should update title and description")
        void shouldUpdateTitleAndDescription() {
            // Given
            var todo = new Todo("Buy milk", "Lactose-free");

            // When
            todo.update("Buy bread", "Whole grain");

            // Then
            assertThat(todo.getTitle()).isEqualTo("Buy bread");
            assertThat(todo.getDescription()).isEqualTo("Whole grain");
        }

        @Test
        @DisplayName("should update updatedAt when updated")
        void shouldUpdateUpdatedAt_whenUpdated() {
            // Given
            var todo = new Todo("Buy milk", null);
            var before = todo.getUpdatedAt();

            // When
            todo.update("Buy bread", null);

            // Then
            assertThat(todo.getUpdatedAt()).isAfterOrEqualTo(before);
        }

        @Test
        @DisplayName("should allow updating description to null")
        void shouldAllowUpdatingDescriptionToNull() {
            // Given
            var todo = new Todo("Buy milk", "Lactose-free");

            // When
            todo.update("Buy milk", null);

            // Then
            assertThat(todo.getDescription()).isNull();
        }
    }
}
