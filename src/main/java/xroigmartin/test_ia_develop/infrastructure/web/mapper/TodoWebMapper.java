package xroigmartin.test_ia_develop.infrastructure.web.mapper;

import lombok.experimental.UtilityClass;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.domain.model.TodoTitle;
import xroigmartin.test_ia_develop.domain.port.in.CreateTodoCommand;
import xroigmartin.test_ia_develop.domain.port.in.UpdateTodoCommand;
import xroigmartin.test_ia_develop.infrastructure.web.dto.CreateTodoRequest;
import xroigmartin.test_ia_develop.infrastructure.web.dto.TodoResponse;
import xroigmartin.test_ia_develop.infrastructure.web.dto.UpdateTodoRequest;

@UtilityClass
public class TodoWebMapper {

    public TodoResponse toResponse(Todo todo) {
        return new TodoResponse(
                todo.getId().value(),
                todo.getTitle().value(),
                todo.getDescription(),
                todo.isCompleted(),
                todo.getCreatedAt(),
                todo.getUpdatedAt()
        );
    }

    public CreateTodoCommand toCreateCommand(CreateTodoRequest request) {
        return new CreateTodoCommand(
                TodoTitle.of(request.title()),
                request.description()
        );
    }

    public UpdateTodoCommand toUpdateCommand(TodoId id, UpdateTodoRequest request) {
        return new UpdateTodoCommand(
                id,
                TodoTitle.of(request.title()),
                request.description()
        );
    }
}
