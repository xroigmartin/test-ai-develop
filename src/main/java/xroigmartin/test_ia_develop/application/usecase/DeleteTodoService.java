package xroigmartin.test_ia_develop.application.usecase;

import xroigmartin.test_ia_develop.domain.exception.TodoNotFoundException;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.domain.port.in.DeleteTodoUseCase;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepositoryPort;

public class DeleteTodoService implements DeleteTodoUseCase {

    private final TodoRepositoryPort repositoryPort;

    public DeleteTodoService(TodoRepositoryPort repositoryPort) {
        this.repositoryPort = repositoryPort;
    }

    @Override
    public void execute(TodoId id) {
        if (!repositoryPort.existsById(id)) {
            throw new TodoNotFoundException(id);
        }
        repositoryPort.deleteById(id);
    }
}
