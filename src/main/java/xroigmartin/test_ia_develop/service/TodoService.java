package xroigmartin.test_ia_develop.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import xroigmartin.test_ia_develop.domain.Todo;
import xroigmartin.test_ia_develop.dto.TodoRequest;
import xroigmartin.test_ia_develop.repository.TodoRepository;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TodoService {

    private final TodoRepository todoRepository;

    public List<Todo> findAll() {
        return todoRepository.findAll();
    }

    public Todo findById(Long id) {
        return todoRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Todo not found: " + id));
    }

    @Transactional
    public Todo create(TodoRequest request) {
        Todo todo = new Todo();
        todo.setTitle(request.getTitle());
        todo.setDescription(request.getDescription());
        return todoRepository.save(todo);
    }

    @Transactional
    public Todo update(Long id, TodoRequest request) {
        Todo todo = findById(id);
        todo.setTitle(request.getTitle());
        todo.setDescription(request.getDescription());
        return todoRepository.save(todo);
    }

    @Transactional
    public Todo complete(Long id) {
        Todo todo = findById(id);
        todo.setCompleted(true);
        return todoRepository.save(todo);
    }

    @Transactional
    public void delete(Long id) {
        todoRepository.delete(findById(id));
    }
}
