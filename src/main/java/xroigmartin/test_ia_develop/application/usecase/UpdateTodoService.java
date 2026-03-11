package xroigmartin.test_ia_develop.application.usecase;

import xroigmartin.test_ia_develop.domain.exception.TodoNotFoundException;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.port.in.UpdateTodoCommand;
import xroigmartin.test_ia_develop.domain.port.in.UpdateTodoUseCase;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepositoryPort;

public class UpdateTodoService implements UpdateTodoUseCase {

    private final TodoRepositoryPort repositoryPort;

    public UpdateTodoService(TodoRepositoryPort repositoryPort) {
        this.repositoryPort = repositoryPort;
    }

    @Override
    public Todo execute(UpdateTodoCommand command) {
        var todo = repositoryPort.findById(command.id())
                .orElseThrow(() -> new TodoNotFoundException(command.id()));
        todo.update(command.title(), command.description());
        return repositoryPort.save(todo);
    }
}
