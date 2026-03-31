package xroigmartin.test_ia_develop.domain.port.in;

import xroigmartin.test_ia_develop.domain.model.Todo;

public interface GetTodoByIdUseCase {

    Todo getTodoById(Long id);
}
