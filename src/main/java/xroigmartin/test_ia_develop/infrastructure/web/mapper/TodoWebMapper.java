package xroigmartin.test_ia_develop.infrastructure.web.mapper;

import lombok.experimental.UtilityClass;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.infrastructure.web.dto.TodoResponse;

@UtilityClass
public class TodoWebMapper {

    public TodoResponse toResponse(Todo todo) {
        if (todo == null) throw new IllegalArgumentException("todo must not be null");
        return new TodoResponse(
                todo.getId(),
                todo.getTitle(),
                todo.getDescription(),
                todo.isCompleted(),
                todo.getCreatedAt(),
                todo.getUpdatedAt()
        );
    }
}
