package xroigmartin.test_ia_develop.domain.port.in;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import xroigmartin.test_ia_develop.domain.model.Todo;

public interface GetAllTodosUseCase {

    Page<Todo> getAllTodos(Pageable pageable, Boolean completed);
}
