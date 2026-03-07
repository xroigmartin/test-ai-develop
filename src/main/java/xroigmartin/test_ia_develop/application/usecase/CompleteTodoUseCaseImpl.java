package xroigmartin.test_ia_develop.application.usecase;

import org.springframework.stereotype.Service;
import xroigmartin.test_ia_develop.domain.exception.TodoNotFoundException;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.domain.port.in.CompleteTodoUseCase;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepositoryPort;

@Service
public class CompleteTodoUseCaseImpl implements CompleteTodoUseCase {

    private final TodoRepositoryPort todoRepositoryPort;

    public CompleteTodoUseCaseImpl(TodoRepositoryPort todoRepositoryPort) {
        this.todoRepositoryPort = todoRepositoryPort;
    }

    @Override
    public Todo execute(String id) {
        var todoId = TodoId.of(id);
        var todo = todoRepositoryPort.findById(todoId)
                .orElseThrow(() -> new TodoNotFoundException(id));
        todo.complete();
        return todoRepositoryPort.save(todo);
    }
}
