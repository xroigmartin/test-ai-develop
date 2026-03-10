package xroigmartin.test_ia_develop.infrastructure.persistence.mapper;

import lombok.experimental.UtilityClass;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.domain.model.TodoTitle;
import xroigmartin.test_ia_develop.infrastructure.persistence.entity.TodoJpaEntity;

@UtilityClass
public class TodoPersistenceMapper {

    public TodoJpaEntity toEntity(Todo todo) {
        return TodoJpaEntity.builder()
                .id(todo.getId().value())
                .title(todo.getTitle().value())
                .description(todo.getDescription())
                .completed(todo.isCompleted())
                .createdAt(todo.getCreatedAt())
                .updatedAt(todo.getUpdatedAt())
                .build();
    }

    public Todo toDomain(TodoJpaEntity entity) {
        return Todo.builder()
                .id(TodoId.of(entity.getId()))
                .title(TodoTitle.of(entity.getTitle()))
                .description(entity.getDescription())
                .completed(entity.isCompleted())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
