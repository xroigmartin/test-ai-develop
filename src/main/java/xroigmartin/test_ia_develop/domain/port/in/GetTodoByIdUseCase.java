package xroigmartin.test_ia_develop.domain.port.in;

import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoId;

public interface GetTodoByIdUseCase {

    Todo getTodoById(TodoId id);
}
