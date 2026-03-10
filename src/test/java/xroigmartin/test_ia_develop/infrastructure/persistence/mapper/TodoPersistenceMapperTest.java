package xroigmartin.test_ia_develop.infrastructure.persistence.mapper;

import org.junit.jupiter.api.Test;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.domain.model.TodoTitle;
import xroigmartin.test_ia_develop.infrastructure.persistence.entity.TodoJpaEntity;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

class TodoPersistenceMapperTest {

    @Test
    void should_map_todo_domain_to_jpa_entity() {
        var todo = Todo.create(TodoId.newId(), TodoTitle.of("Task"), "Description");

        var entity = TodoPersistenceMapper.toEntity(todo);

        assertThat(entity.getId()).isEqualTo(todo.getId().value());
        assertThat(entity.getTitle()).isEqualTo(todo.getTitle().value());
        assertThat(entity.getDescription()).isEqualTo(todo.getDescription());
        assertThat(entity.isCompleted()).isEqualTo(todo.isCompleted());
        assertThat(entity.getCreatedAt()).isEqualTo(todo.getCreatedAt());
        assertThat(entity.getUpdatedAt()).isEqualTo(todo.getUpdatedAt());
    }

    @Test
    void should_map_jpa_entity_to_todo_domain() {
        var now = Instant.now();
        var entity = TodoJpaEntity.builder()
                .id(UUID.randomUUID().toString())
                .title("Task")
                .description("Description")
                .completed(false)
                .createdAt(now)
                .updatedAt(now)
                .build();

        var todo = TodoPersistenceMapper.toDomain(entity);

        assertThat(todo.getId().value()).isEqualTo(entity.getId());
        assertThat(todo.getTitle().value()).isEqualTo(entity.getTitle());
        assertThat(todo.getDescription()).isEqualTo(entity.getDescription());
        assertThat(todo.isCompleted()).isEqualTo(entity.isCompleted());
        assertThat(todo.getCreatedAt()).isEqualTo(entity.getCreatedAt());
        assertThat(todo.getUpdatedAt()).isEqualTo(entity.getUpdatedAt());
    }

    @Test
    void should_map_todo_with_null_description_to_entity() {
        var todo = Todo.create(TodoId.newId(), TodoTitle.of("Task"), null);

        var entity = TodoPersistenceMapper.toEntity(todo);

        assertThat(entity.getDescription()).isNull();
    }

    @Test
    void should_map_entity_with_null_description_to_domain() {
        var now = Instant.now();
        var entity = TodoJpaEntity.builder()
                .id(UUID.randomUUID().toString())
                .title("Task")
                .description(null)
                .completed(false)
                .createdAt(now)
                .updatedAt(now)
                .build();

        var todo = TodoPersistenceMapper.toDomain(entity);

        assertThat(todo.getDescription()).isNull();
    }
}
