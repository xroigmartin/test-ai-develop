package xroigmartin.test_ia_develop.application.usecase;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import xroigmartin.test_ia_develop.domain.exception.TodoNotFoundException;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.port.in.CompleteTodoUseCase;
import xroigmartin.test_ia_develop.domain.port.in.CreateTodoUseCase;
import xroigmartin.test_ia_develop.domain.port.in.DeleteTodoUseCase;
import xroigmartin.test_ia_develop.domain.port.in.GetAllTodosUseCase;
import xroigmartin.test_ia_develop.domain.port.in.GetTodoByIdUseCase;
import xroigmartin.test_ia_develop.domain.port.in.UpdateTodoUseCase;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepositoryPort;

@Service
public class TodoUseCaseImpl implements CreateTodoUseCase, GetAllTodosUseCase, GetTodoByIdUseCase,
        UpdateTodoUseCase, CompleteTodoUseCase, DeleteTodoUseCase {

    private final TodoRepositoryPort repository;

    public TodoUseCaseImpl(TodoRepositoryPort repository) {
        this.repository = repository;
    }

    @Override
    public Todo createTodo(String title, String description) {
        var todo = new Todo(title, description);
        return repository.save(todo);
    }

    @Override
    public Page<Todo> getAllTodos(Pageable pageable, Boolean completed) {
        return repository.findAll(pageable, completed);
    }

    @Override
    public Todo getTodoById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new TodoNotFoundException(id));
    }

    @Override
    public Todo updateTodo(Long id, String title, String description) {
        var todo = getTodoById(id);
        todo.update(title, description);
        return repository.save(todo);
    }

    @Override
    public Todo completeTodo(Long id) {
        var todo = getTodoById(id);
        todo.complete();
        return repository.save(todo);
    }

    @Override
    public void deleteTodo(Long id) {
        repository.deleteById(id);
    }
}
