package xroigmartin.test_ia_develop.infrastructure.persistence.mapper;

import org.junit.jupiter.api.Test;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.infrastructure.persistence.entity.TodoJpaEntity;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

class TodoPersistenceMapperTest {

    private final TodoPersistenceMapper mapper = new TodoPersistenceMapper();

    @Test
    void shouldMapJpaEntityToDomain() {
        TodoJpaEntity entity = new TodoJpaEntity();
        entity.setId(1L);
        entity.setTitle("Comprar leche");
        entity.setDescription("Sin lactosa");
        entity.setCompleted(false);
        LocalDateTime now = LocalDateTime.now();
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);

        Todo domain = mapper.toDomain(entity);

        assertThat(domain.getId().value()).isEqualTo(1L);
        assertThat(domain.getTitle()).isEqualTo("Comprar leche");
        assertThat(domain.getDescription()).isEqualTo("Sin lactosa");
        assertThat(domain.isCompleted()).isFalse();
        assertThat(domain.getCreatedAt()).isEqualTo(now);
        assertThat(domain.getUpdatedAt()).isEqualTo(now);
    }

    @Test
    void shouldMapNullDescriptionFromEntity() {
        TodoJpaEntity entity = new TodoJpaEntity();
        entity.setId(1L);
        entity.setTitle("Tarea");
        entity.setDescription(null);
        entity.setCompleted(false);

        Todo domain = mapper.toDomain(entity);

        assertThat(domain.getDescription()).isNull();
    }

    @Test
    void shouldMapCompletedFlagFromEntity() {
        TodoJpaEntity entity = new TodoJpaEntity();
        entity.setId(2L);
        entity.setTitle("Completada");
        entity.setCompleted(true);

        Todo domain = mapper.toDomain(entity);

        assertThat(domain.isCompleted()).isTrue();
    }

    @Test
    void shouldMapDomainToEntityWithId() {
        Todo todo = Todo.create("Comprar pan", "Con semillas");
        todo.setId(new TodoId(5L));

        TodoJpaEntity entity = mapper.toEntity(todo);

        assertThat(entity.getId()).isEqualTo(5L);
        assertThat(entity.getTitle()).isEqualTo("Comprar pan");
        assertThat(entity.getDescription()).isEqualTo("Con semillas");
        assertThat(entity.isCompleted()).isFalse();
    }

    @Test
    void shouldMapDomainToEntityWithoutId() {
        Todo todo = Todo.create("Nueva tarea", null);

        TodoJpaEntity entity = mapper.toEntity(todo);

        assertThat(entity.getId()).isNull();
        assertThat(entity.getTitle()).isEqualTo("Nueva tarea");
        assertThat(entity.getDescription()).isNull();
    }
}
