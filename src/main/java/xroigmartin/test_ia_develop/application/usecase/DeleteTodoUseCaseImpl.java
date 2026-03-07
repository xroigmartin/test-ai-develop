package xroigmartin.test_ia_develop.application.usecase;

import org.springframework.stereotype.Service;
import xroigmartin.test_ia_develop.domain.exception.TodoNotFoundException;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.domain.port.in.DeleteTodoUseCase;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepositoryPort;

@Service
public class DeleteTodoUseCaseImpl implements DeleteTodoUseCase {

    private final TodoRepositoryPort todoRepositoryPort;

    public DeleteTodoUseCaseImpl(TodoRepositoryPort todoRepositoryPort) {
        this.todoRepositoryPort = todoRepositoryPort;
    }

    @Override
    public void execute(String id) {
        var todoId = TodoId.of(id);
        if (todoRepositoryPort.findById(todoId).isEmpty()) {
            throw new TodoNotFoundException(id);
        }
        todoRepositoryPort.deleteById(todoId);
    }
}
