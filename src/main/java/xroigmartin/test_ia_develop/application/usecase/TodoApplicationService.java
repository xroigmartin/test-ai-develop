package xroigmartin.test_ia_develop.application.usecase;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import xroigmartin.test_ia_develop.domain.exception.TodoNotFoundException;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.port.in.*;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepository;

@Service
public class TodoApplicationService implements
        CreateTodoUseCase,
        GetTodoByIdUseCase,
        GetAllTodosUseCase,
        UpdateTodoUseCase,
        CompleteTodoUseCase,
        DeleteTodoUseCase {

    private final TodoRepository todoRepository;

    public TodoApplicationService(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    @Override
    public Todo createTodo(String title, String description) {
        Todo todo = Todo.create(title, description);
        return todoRepository.save(todo);
    }

    @Override
    public Todo getTodoById(Long id) {
        return todoRepository.findById(id)
                .orElseThrow(() -> new TodoNotFoundException(id));
    }

    @Override
    public Page<Todo> getAllTodos(Boolean completed, Pageable pageable) {
        return todoRepository.findAll(completed, pageable);
    }

    @Override
    public Todo updateTodo(Long id, String title, String description) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new TodoNotFoundException(id));
        todo.updateTitle(title);
        todo.updateDescription(description);
        return todoRepository.save(todo);
    }

    @Override
    public Todo completeTodo(Long id) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new TodoNotFoundException(id));
        todo.markAsCompleted();
        return todoRepository.save(todo);
    }

    @Override
    public void deleteTodo(Long id) {
        if (!todoRepository.existsById(id)) {
            throw new TodoNotFoundException(id);
        }
        todoRepository.deleteById(id);
    }
}
