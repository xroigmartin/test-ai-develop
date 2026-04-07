package xroigmartin.test_ia_develop.application.usecase;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import xroigmartin.test_ia_develop.domain.exception.TodoNotFoundException;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.port.in.*;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepositoryPort;

@Service
@Transactional
public class TodoService implements CreateTodoUseCase, GetTodoByIdUseCase, ListTodosUseCase,
        UpdateTodoUseCase, CompleteTodoUseCase, DeleteTodoUseCase {

    private final TodoRepositoryPort repository;

    public TodoService(TodoRepositoryPort repository) {
        this.repository = repository;
    }

    @Override
    public Todo create(String title, String description) {
        var todo = new Todo(title, description);
        return repository.save(todo);
    }

    @Override
    @Transactional(readOnly = true)
    public Todo getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new TodoNotFoundException(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Todo> list(Boolean completed, Pageable pageable) {
        return repository.findAll(completed, pageable);
    }

    @Override
    public Todo update(Long id, String title, String description) {
        var todo = getById(id);
        todo.update(title, description);
        return repository.save(todo);
    }

    @Override
    public Todo complete(Long id) {
        var todo = getById(id);
        todo.complete();
        return repository.save(todo);
    }

    @Override
    public void delete(Long id) {
        getById(id);
        repository.deleteById(id);
    }
}
