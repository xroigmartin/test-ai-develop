package xroigmartin.test_ia_develop.infrastructure.persistence.mapper;

import lombok.experimental.UtilityClass;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.infrastructure.persistence.entity.TodoJpaEntity;

@UtilityClass
public class TodoPersistenceMapper {

    public static Todo toDomain(TodoJpaEntity entity) {
        if (entity == null) {
            throw new IllegalArgumentException("entity must not be null");
        }
        return new Todo(
                entity.getId(),
                entity.getTitle(),
                entity.getDescription(),
                entity.isCompleted(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public static TodoJpaEntity toEntity(Todo domain) {
        if (domain == null) {
            throw new IllegalArgumentException("domain must not be null");
        }
        return TodoJpaEntity.builder()
                .id(domain.getId())
                .title(domain.getTitle())
                .description(domain.getDescription())
                .completed(domain.isCompleted())
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getUpdatedAt())
                .build();
    }
}
