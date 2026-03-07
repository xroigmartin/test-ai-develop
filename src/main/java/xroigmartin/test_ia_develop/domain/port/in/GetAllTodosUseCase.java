package xroigmartin.test_ia_develop.domain.port.in;

import xroigmartin.test_ia_develop.domain.model.Todo;

import java.util.List;

public interface GetAllTodosUseCase {

    List<Todo> getAllTodos();
}
