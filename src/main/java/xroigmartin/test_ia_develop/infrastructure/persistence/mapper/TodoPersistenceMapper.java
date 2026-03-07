package xroigmartin.test_ia_develop.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.domain.model.TodoTitle;
import xroigmartin.test_ia_develop.infrastructure.persistence.entity.TodoJpaEntity;

@Component
public class TodoPersistenceMapper {

    public TodoJpaEntity toJpaEntity(Todo todo) {
        return TodoJpaEntity.builder()
                .id(todo.getId().value())
                .title(todo.getTitle().value())
                .description(todo.getDescription().orElse(null))
                .completed(todo.isCompleted())
                .createdAt(todo.getCreatedAt())
                .updatedAt(todo.getUpdatedAt())
                .build();
    }

    public Todo toDomain(TodoJpaEntity entity) {
        return Todo.reconstitute(
                new TodoId(entity.getId()),
                new TodoTitle(entity.getTitle()),
                entity.getDescription(),
                entity.isCompleted(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
