package xroigmartin.test_ia_develop.application.usecase;

import org.springframework.stereotype.Service;
import xroigmartin.test_ia_develop.domain.exception.TodoNotFoundException;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.domain.port.in.GetTodoByIdUseCase;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepositoryPort;

@Service
public class GetTodoByIdUseCaseImpl implements GetTodoByIdUseCase {

    private final TodoRepositoryPort todoRepositoryPort;

    public GetTodoByIdUseCaseImpl(TodoRepositoryPort todoRepositoryPort) {
        this.todoRepositoryPort = todoRepositoryPort;
    }

    @Override
    public Todo execute(String id) {
        var todoId = TodoId.of(id);
        return todoRepositoryPort.findById(todoId)
                .orElseThrow(() -> new TodoNotFoundException(id));
    }
}
