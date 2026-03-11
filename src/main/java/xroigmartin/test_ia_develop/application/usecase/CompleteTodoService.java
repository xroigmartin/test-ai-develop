package xroigmartin.test_ia_develop.application.usecase;

import xroigmartin.test_ia_develop.domain.exception.TodoNotFoundException;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.domain.port.in.CompleteTodoUseCase;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepositoryPort;

public class CompleteTodoService implements CompleteTodoUseCase {

    private final TodoRepositoryPort repositoryPort;

    public CompleteTodoService(TodoRepositoryPort repositoryPort) {
        this.repositoryPort = repositoryPort;
    }

    @Override
    public Todo execute(TodoId id) {
        var todo = repositoryPort.findById(id)
                .orElseThrow(() -> new TodoNotFoundException(id));
        todo.complete();
        return repositoryPort.save(todo);
    }
}
