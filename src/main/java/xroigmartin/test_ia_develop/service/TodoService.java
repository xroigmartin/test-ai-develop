package xroigmartin.test_ia_develop.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import xroigmartin.test_ia_develop.dto.CreateTodoRequest;
import xroigmartin.test_ia_develop.dto.TodoResponse;
import xroigmartin.test_ia_develop.dto.UpdateTodoRequest;

public interface TodoService {

    TodoResponse create(CreateTodoRequest request);

    TodoResponse findById(Long id);

    Page<TodoResponse> findAll(Pageable pageable, Boolean completed);

    TodoResponse update(Long id, UpdateTodoRequest request);

    TodoResponse complete(Long id);

    void delete(Long id);
}
