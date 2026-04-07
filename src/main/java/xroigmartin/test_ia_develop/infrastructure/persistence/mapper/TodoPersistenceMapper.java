package xroigmartin.test_ia_develop.infrastructure.persistence.mapper;

import lombok.experimental.UtilityClass;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.infrastructure.persistence.entity.TodoEntity;

@UtilityClass
public class TodoPersistenceMapper {

    public static Todo toDomain(TodoEntity entity) {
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

    public static TodoEntity toEntity(Todo domain) {
        if (domain == null) throw new IllegalArgumentException("domain must not be null");
        var entity = new TodoEntity();
        entity.setId(domain.getId());
        entity.setTitle(domain.getTitle());
        entity.setDescription(domain.getDescription());
        entity.setCompleted(domain.isCompleted());
        entity.setCreatedAt(domain.getCreatedAt());
        entity.setUpdatedAt(domain.getUpdatedAt());
        return entity;
    }
}
