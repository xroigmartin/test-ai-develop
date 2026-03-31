package xroigmartin.test_ia_develop.infrastructure.web.mapper;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import xroigmartin.test_ia_develop.domain.model.Todo;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("TodoWebMapper tests")
class TodoWebMapperTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 3, 31, 10, 0);

    @Nested
    @DisplayName("toResponse()")
    class ToResponse {

        @Test
        @DisplayName("should map all fields correctly from domain to response")
        void shouldMapAllFields_fromDomainToResponse() {
            // Given
            var todo = new Todo(1L, "Comprar leche", "Sin lactosa", false, NOW, NOW);

            // When
            var result = TodoWebMapper.toResponse(todo);

            // Then
            assertThat(result.id()).isEqualTo(1L);
            assertThat(result.title()).isEqualTo("Comprar leche");
            assertThat(result.description()).isEqualTo("Sin lactosa");
            assertThat(result.completed()).isFalse();
            assertThat(result.createdAt()).isEqualTo(NOW);
            assertThat(result.updatedAt()).isEqualTo(NOW);
        }

        @Test
        @DisplayName("should map completed=true correctly")
        void shouldMapCompleted_whenTodoIsCompleted() {
            // Given
            var todo = new Todo(2L, "Tarea completada", null, true, NOW, NOW);

            // When
            var result = TodoWebMapper.toResponse(todo);

            // Then
            assertThat(result.completed()).isTrue();
            assertThat(result.description()).isNull();
        }

        @Test
        @DisplayName("should throw IllegalArgumentException when todo is null")
        void shouldThrow_whenTodoIsNull() {
            assertThatThrownBy(() -> TodoWebMapper.toResponse(null))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }
}
