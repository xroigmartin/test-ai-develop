package xroigmartin.test_ia_develop.application.usecase;

import org.springframework.stereotype.Service;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.domain.model.TodoNotFoundException;
import xroigmartin.test_ia_develop.domain.model.TodoTitle;
import xroigmartin.test_ia_develop.domain.port.in.CompleteTodoUseCase;
import xroigmartin.test_ia_develop.domain.port.in.CreateTodoCommand;
import xroigmartin.test_ia_develop.domain.port.in.CreateTodoUseCase;
import xroigmartin.test_ia_develop.domain.port.in.DeleteTodoUseCase;
import xroigmartin.test_ia_develop.domain.port.in.GetAllTodosUseCase;
import xroigmartin.test_ia_develop.domain.port.in.GetTodoByIdUseCase;
import xroigmartin.test_ia_develop.domain.port.in.UpdateTodoCommand;
import xroigmartin.test_ia_develop.domain.port.in.UpdateTodoUseCase;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepositoryPort;

import java.util.List;

@Service
public class TodoService implements
        GetAllTodosUseCase,
        GetTodoByIdUseCase,
        CreateTodoUseCase,
        UpdateTodoUseCase,
        CompleteTodoUseCase,
        DeleteTodoUseCase {

    private final TodoRepositoryPort repository;

    public TodoService(TodoRepositoryPort repository) {
        this.repository = repository;
    }

    @Override
    public List<Todo> getAllTodos() {
        return repository.findAll();
    }

    @Override
    public Todo getTodoById(TodoId id) {
        return repository.findById(id)
                .orElseThrow(() -> new TodoNotFoundException(id));
    }

    @Override
    public Todo createTodo(CreateTodoCommand command) {
        var todo = Todo.create(TodoId.generate(), new TodoTitle(command.title()), command.description());
        return repository.save(todo);
    }

    @Override
    public Todo updateTodo(UpdateTodoCommand command) {
        var existing = repository.findById(command.id())
                .orElseThrow(() -> new TodoNotFoundException(command.id()));
        var updated = existing.update(new TodoTitle(command.title()), command.description());
        return repository.save(updated);
    }

    @Override
    public Todo completeTodo(TodoId id) {
        var existing = repository.findById(id)
                .orElseThrow(() -> new TodoNotFoundException(id));
        var completed = existing.complete();
        return repository.save(completed);
    }

    @Override
    public void deleteTodo(TodoId id) {
        repository.findById(id)
                .orElseThrow(() -> new TodoNotFoundException(id));
        repository.deleteById(id);
    }
}
