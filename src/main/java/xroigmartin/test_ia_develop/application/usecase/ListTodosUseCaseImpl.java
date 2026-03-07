package xroigmartin.test_ia_develop.application.usecase;

import org.springframework.stereotype.Service;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.port.in.ListTodosUseCase;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepositoryPort;

import java.util.List;

@Service
public class ListTodosUseCaseImpl implements ListTodosUseCase {

    private final TodoRepositoryPort todoRepositoryPort;

    public ListTodosUseCaseImpl(TodoRepositoryPort todoRepositoryPort) {
        this.todoRepositoryPort = todoRepositoryPort;
    }

    @Override
    public List<Todo> execute() {
        return todoRepositoryPort.findAll();
    }
}
