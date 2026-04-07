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

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 4, 7, 10, 0);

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
        @DisplayName("should throw when entity is null")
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
            var domain = new Todo(1L, "Comprar pan", "Integral", true, NOW, NOW);

            // When
            var result = TodoPersistenceMapper.toEntity(domain);

            // Then
            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getTitle()).isEqualTo("Comprar pan");
            assertThat(result.getDescription()).isEqualTo("Integral");
            assertThat(result.isCompleted()).isTrue();
            assertThat(result.getCreatedAt()).isEqualTo(NOW);
            assertThat(result.getUpdatedAt()).isEqualTo(NOW);
        }

        @Test
        @DisplayName("should throw when domain is null")
        void shouldThrow_whenDomainIsNull() {
            assertThatThrownBy(() -> TodoPersistenceMapper.toEntity(null))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }
}
