package xroigmartin.test_ia_develop.application.usecase;

import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.domain.port.in.CreateTodoCommand;
import xroigmartin.test_ia_develop.domain.port.in.CreateTodoUseCase;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepositoryPort;

public class CreateTodoService implements CreateTodoUseCase {

    private final TodoRepositoryPort repositoryPort;

    public CreateTodoService(TodoRepositoryPort repositoryPort) {
        this.repositoryPort = repositoryPort;
    }

    @Override
    public Todo execute(CreateTodoCommand command) {
        var todo = Todo.create(TodoId.newId(), command.title(), command.description());
        return repositoryPort.save(todo);
    }
}
