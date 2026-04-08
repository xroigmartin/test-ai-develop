package xroigmartin.test_ia_develop.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.infrastructure.persistence.entity.TodoJpaEntity;

@Component
public class TodoPersistenceMapper {

    public Todo toDomain(TodoJpaEntity entity) {
        Todo todo = Todo.create(entity.getTitle(), entity.getDescription());
        todo.setId(new TodoId(entity.getId()));
        todo.setCreatedAt(entity.getCreatedAt());
        todo.setUpdatedAt(entity.getUpdatedAt());
        if (entity.isCompleted()) {
            todo.markAsCompleted();
        }
        return todo;
    }

    public TodoJpaEntity toEntity(Todo todo) {
        TodoJpaEntity entity = new TodoJpaEntity();
        if (todo.getId() != null) {
            entity.setId(todo.getId().value());
        }
        entity.setTitle(todo.getTitle());
        entity.setDescription(todo.getDescription());
        entity.setCompleted(todo.isCompleted());
        return entity;
    }
}
