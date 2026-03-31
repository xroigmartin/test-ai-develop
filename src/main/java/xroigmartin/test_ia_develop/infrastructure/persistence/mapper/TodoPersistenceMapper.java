package xroigmartin.test_ia_develop.infrastructure.persistence.mapper;

import lombok.experimental.UtilityClass;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.infrastructure.persistence.entity.TodoEntity;

@UtilityClass
public class TodoPersistenceMapper {

    public Todo toDomain(TodoEntity entity) {
        if (entity == null) throw new IllegalArgumentException("entity must not be null");
        return new Todo(
                entity.getId(),
                entity.getTitle(),
                entity.getDescription(),
                entity.isCompleted(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public TodoEntity toEntity(Todo todo) {
        if (todo == null) throw new IllegalArgumentException("todo must not be null");
        var entity = new TodoEntity();
        entity.setId(todo.getId());
        entity.setTitle(todo.getTitle());
        entity.setDescription(todo.getDescription());
        entity.setCompleted(todo.isCompleted());
        entity.setCreatedAt(todo.getCreatedAt());
        entity.setUpdatedAt(todo.getUpdatedAt());
        return entity;
    }
}
