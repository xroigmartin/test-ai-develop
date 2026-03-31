package xroigmartin.test_ia_develop.infrastructure.web.mapper;

import lombok.experimental.UtilityClass;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.infrastructure.web.dto.TodoResponse;

@UtilityClass
public class TodoWebMapper {

    public static TodoResponse toResponse(Todo domain) {
        if (domain == null) {
            throw new IllegalArgumentException("domain must not be null");
        }
        return new TodoResponse(
                domain.getId(),
                domain.getTitle(),
                domain.getDescription(),
                domain.isCompleted(),
                domain.getCreatedAt(),
                domain.getUpdatedAt()
        );
    }
}
