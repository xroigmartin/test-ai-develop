package xroigmartin.test_ia_develop.application.usecase;

import xroigmartin.test_ia_develop.domain.exception.TodoNotFoundException;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.domain.port.in.GetTodoByIdUseCase;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepositoryPort;

public class GetTodoByIdService implements GetTodoByIdUseCase {

    private final TodoRepositoryPort repositoryPort;

    public GetTodoByIdService(TodoRepositoryPort repositoryPort) {
        this.repositoryPort = repositoryPort;
    }

    @Override
    public Todo execute(TodoId id) {
        return repositoryPort.findById(id)
                .orElseThrow(() -> new TodoNotFoundException(id));
    }
}
