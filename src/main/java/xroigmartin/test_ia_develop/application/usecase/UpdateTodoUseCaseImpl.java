package xroigmartin.test_ia_develop.application.usecase;

import org.springframework.stereotype.Service;
import xroigmartin.test_ia_develop.domain.exception.TodoNotFoundException;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.domain.model.TodoTitle;
import xroigmartin.test_ia_develop.domain.port.in.UpdateTodoUseCase;
import xroigmartin.test_ia_develop.domain.port.in.command.UpdateTodoCommand;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepositoryPort;

@Service
public class UpdateTodoUseCaseImpl implements UpdateTodoUseCase {

    private final TodoRepositoryPort todoRepositoryPort;

    public UpdateTodoUseCaseImpl(TodoRepositoryPort todoRepositoryPort) {
        this.todoRepositoryPort = todoRepositoryPort;
    }

    @Override
    public Todo execute(UpdateTodoCommand command) {
        var todoId = TodoId.of(command.id());
        var todo = todoRepositoryPort.findById(todoId)
                .orElseThrow(() -> new TodoNotFoundException(command.id()));
        todo.update(new TodoTitle(command.title()), command.description());
        return todoRepositoryPort.save(todo);
    }
}
