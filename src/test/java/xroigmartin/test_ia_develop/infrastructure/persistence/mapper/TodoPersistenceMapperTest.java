package xroigmartin.test_ia_develop.infrastructure.persistence.mapper;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.infrastructure.persistence.entity.TodoEntity;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("TodoPersistenceMapper tests")
class TodoPersistenceMapperTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 3, 31, 10, 0);

    @Nested
    @DisplayName("toDomain()")
    class ToDomain {

        @Test
        @DisplayName("should map all fields correctly from entity to domain")
        void shouldMapAllFields_fromEntityToDomain() {
            // Given
            var entity = new TodoEntity();
            entity.setId(1L);
            entity.setTitle("Comprar leche");
            entity.setDescription("Sin lactosa");
            entity.setCompleted(false);
            entity.setCreatedAt(NOW);
            entity.setUpdatedAt(NOW);

            // When
            var result = TodoPersistenceMapper.toDomain(entity);

            // Then
            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getTitle()).isEqualTo("Comprar leche");
            assertThat(result.getDescription()).isEqualTo("Sin lactosa");
            assertThat(result.isCompleted()).isFalse();
            assertThat(result.getCreatedAt()).isEqualTo(NOW);
            assertThat(result.getUpdatedAt()).isEqualTo(NOW);
        }

        @Test
        @DisplayName("should map completed=true correctly")
        void shouldMapCompletedTrue_whenEntityIsCompleted() {
            // Given
            var entity = new TodoEntity();
            entity.setId(2L);
            entity.setTitle("Tarea");
            entity.setCompleted(true);
            entity.setCreatedAt(NOW);
            entity.setUpdatedAt(NOW);

            // When
            var result = TodoPersistenceMapper.toDomain(entity);

            // Then
            assertThat(result.isCompleted()).isTrue();
        }

        @Test
        @DisplayName("should map null description correctly")
        void shouldMapNullDescription_whenDescriptionIsNull() {
            // Given
            var entity = new TodoEntity();
            entity.setId(3L);
            entity.setTitle("Tarea sin descripción");
            entity.setDescription(null);
            entity.setCompleted(false);
            entity.setCreatedAt(NOW);
            entity.setUpdatedAt(NOW);

            // When
            var result = TodoPersistenceMapper.toDomain(entity);

            // Then
            assertThat(result.getDescription()).isNull();
        }

        @Test
        @DisplayName("should throw IllegalArgumentException when entity is null")
        void shouldThrow_whenEntityIsNull() {
            assertThatThrownBy(() -> TodoPersistenceMapper.toDomain(null))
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
            var domain = new Todo(1L, "Comprar leche", "Sin lactosa", false, NOW, NOW);

            // When
            var result = TodoPersistenceMapper.toEntity(domain);

            // Then
            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getTitle()).isEqualTo("Comprar leche");
            assertThat(result.getDescription()).isEqualTo("Sin lactosa");
            assertThat(result.isCompleted()).isFalse();
            assertThat(result.getCreatedAt()).isEqualTo(NOW);
            assertThat(result.getUpdatedAt()).isEqualTo(NOW);
        }

        @Test
        @DisplayName("should map null id when domain has no id (new todo)")
        void shouldMapNullId_whenDomainHasNoId() {
            // Given
            var domain = new Todo("Nueva tarea", null);

            // When
            var result = TodoPersistenceMapper.toEntity(domain);

            // Then
            assertThat(result.getId()).isNull();
        }

        @Test
        @DisplayName("should throw IllegalArgumentException when domain is null")
        void shouldThrow_whenDomainIsNull() {
            assertThatThrownBy(() -> TodoPersistenceMapper.toEntity(null))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }
}
