package xroigmartin.test_ia_develop.application.usecase;

import org.springframework.stereotype.Service;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.domain.model.TodoTitle;
import xroigmartin.test_ia_develop.domain.port.in.CreateTodoUseCase;
import xroigmartin.test_ia_develop.domain.port.in.command.CreateTodoCommand;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepositoryPort;

@Service
public class CreateTodoUseCaseImpl implements CreateTodoUseCase {

    private final TodoRepositoryPort todoRepositoryPort;

    public CreateTodoUseCaseImpl(TodoRepositoryPort todoRepositoryPort) {
        this.todoRepositoryPort = todoRepositoryPort;
    }

    @Override
    public Todo execute(CreateTodoCommand command) {
        var todoId = TodoId.generate();
        var todoTitle = new TodoTitle(command.title());
        var todo = Todo.create(todoId, todoTitle, command.description());
        return todoRepositoryPort.save(todo);
    }
}
