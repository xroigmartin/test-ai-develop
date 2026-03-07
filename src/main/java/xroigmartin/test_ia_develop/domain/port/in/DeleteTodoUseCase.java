package xroigmartin.test_ia_develop.domain.port.in;

import xroigmartin.test_ia_develop.domain.model.TodoId;

public interface DeleteTodoUseCase {

    void deleteTodo(TodoId id);
}
