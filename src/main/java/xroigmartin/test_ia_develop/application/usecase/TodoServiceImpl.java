package xroigmartin.test_ia_develop.application.usecase;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoNotFoundException;
import xroigmartin.test_ia_develop.domain.port.in.TodoService;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepositoryPort;

@Service
public class TodoServiceImpl implements TodoService {

    private final TodoRepositoryPort todoRepositoryPort;

    public TodoServiceImpl(TodoRepositoryPort todoRepositoryPort) {
        this.todoRepositoryPort = todoRepositoryPort;
    }

    @Override
    public Todo create(String title, String description) {
        var todo = new Todo(title, description);
        return todoRepositoryPort.save(todo);
    }

    @Override
    public Todo findById(Long id) {
        return todoRepositoryPort.findById(id)
                .orElseThrow(() -> new TodoNotFoundException(id));
    }

    @Override
    public Page<Todo> findAll(Pageable pageable, Boolean completed) {
        return todoRepositoryPort.findAll(pageable, completed);
    }

    @Override
    public Todo update(Long id, String title, String description) {
        var todo = findById(id);
        todo.updateTitle(title);
        todo.updateDescription(description);
        return todoRepositoryPort.save(todo);
    }

    @Override
    public Todo complete(Long id) {
        var todo = findById(id);
        todo.complete();
        return todoRepositoryPort.save(todo);
    }

    @Override
    public void deleteById(Long id) {
        findById(id);
        todoRepositoryPort.deleteById(id);
    }
}
