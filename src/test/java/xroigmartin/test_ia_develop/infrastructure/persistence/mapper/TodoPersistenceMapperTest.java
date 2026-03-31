package xroigmartin.test_ia_develop.infrastructure.persistence.mapper;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.infrastructure.persistence.entity.TodoJpaEntity;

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
            var entity = TodoJpaEntity.builder()
                    .id(1L)
                    .title("Buy milk")
                    .description("Lactose-free")
                    .completed(false)
                    .createdAt(NOW)
                    .updatedAt(NOW)
                    .build();

            // When
            var result = TodoPersistenceMapper.toDomain(entity);

            // Then
            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getTitle()).isEqualTo("Buy milk");
            assertThat(result.getDescription()).isEqualTo("Lactose-free");
            assertThat(result.isCompleted()).isFalse();
            assertThat(result.getCreatedAt()).isEqualTo(NOW);
            assertThat(result.getUpdatedAt()).isEqualTo(NOW);
        }

        @Test
        @DisplayName("should map completed=true correctly")
        void shouldMapCompletedTrue_whenEntityIsCompleted() {
            // Given
            var entity = TodoJpaEntity.builder()
                    .id(2L).title("Task").description(null)
                    .completed(true).createdAt(NOW).updatedAt(NOW)
                    .build();

            // When
            var result = TodoPersistenceMapper.toDomain(entity);

            // Then
            assertThat(result.isCompleted()).isTrue();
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
            var domain = new Todo(1L, "Buy milk", "Lactose-free", false, NOW, NOW);

            // When
            var result = TodoPersistenceMapper.toEntity(domain);

            // Then
            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getTitle()).isEqualTo("Buy milk");
            assertThat(result.getDescription()).isEqualTo("Lactose-free");
            assertThat(result.isCompleted()).isFalse();
            assertThat(result.getCreatedAt()).isEqualTo(NOW);
            assertThat(result.getUpdatedAt()).isEqualTo(NOW);
        }

        @Test
        @DisplayName("should map null id for new (unsaved) todo")
        void shouldMapNullId_forNewTodo() {
            // Given
            var domain = new Todo("Buy milk", null);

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
