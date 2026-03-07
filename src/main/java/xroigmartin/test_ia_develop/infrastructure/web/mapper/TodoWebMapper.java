package xroigmartin.test_ia_develop.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.infrastructure.web.dto.TodoResponse;

@Component
public class TodoWebMapper {

    public TodoResponse toResponse(Todo todo) {
        return new TodoResponse(
                todo.getId().toString(),
                todo.getTitle().value(),
                todo.getDescription().orElse(null),
                todo.isCompleted(),
                todo.getCreatedAt(),
                todo.getUpdatedAt()
        );
    }
}
