package xroigmartin.test_ia_develop.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import xroigmartin.test_ia_develop.dto.CreateTodoRequest;
import xroigmartin.test_ia_develop.dto.TodoResponse;
import xroigmartin.test_ia_develop.dto.UpdateTodoRequest;
import xroigmartin.test_ia_develop.entity.Todo;
import xroigmartin.test_ia_develop.exception.TodoAlreadyCompletedException;
import xroigmartin.test_ia_develop.exception.TodoNotFoundException;
import xroigmartin.test_ia_develop.repository.TodoRepository;

@Service
@RequiredArgsConstructor
public class TodoServiceImpl implements TodoService {

    private final TodoRepository todoRepository;

    @Override
    @Transactional
    public TodoResponse create(CreateTodoRequest request) {
        var todo = Todo.builder()
                .title(request.title())
                .description(request.description())
                .build();
        return toResponse(todoRepository.save(todo));
    }

    @Override
    @Transactional(readOnly = true)
    public TodoResponse findById(Long id) {
        return todoRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new TodoNotFoundException(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TodoResponse> findAll(Pageable pageable, Boolean completed) {
        if (completed != null) {
            return todoRepository.findByCompleted(completed, pageable).map(this::toResponse);
        }
        return todoRepository.findAll(pageable).map(this::toResponse);
    }

    @Override
    @Transactional
    public TodoResponse update(Long id, UpdateTodoRequest request) {
        var todo = todoRepository.findById(id)
                .orElseThrow(() -> new TodoNotFoundException(id));
        todo.setTitle(request.title());
        todo.setDescription(request.description());
        return toResponse(todo);
    }

    @Override
    @Transactional
    public TodoResponse complete(Long id) {
        var todo = todoRepository.findById(id)
                .orElseThrow(() -> new TodoNotFoundException(id));
        if (todo.isCompleted()) {
            throw new TodoAlreadyCompletedException(id);
        }
        todo.setCompleted(true);
        return toResponse(todo);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        var todo = todoRepository.findById(id)
                .orElseThrow(() -> new TodoNotFoundException(id));
        todoRepository.delete(todo);
    }

    private TodoResponse toResponse(Todo todo) {
        return new TodoResponse(
                todo.getId(),
                todo.getTitle(),
                todo.getDescription(),
                todo.isCompleted(),
                todo.getCreatedAt(),
                todo.getUpdatedAt()
        );
    }
}
