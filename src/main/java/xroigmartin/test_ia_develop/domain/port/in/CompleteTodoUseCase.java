package xroigmartin.test_ia_develop.domain.port.in;

import xroigmartin.test_ia_develop.domain.model.Todo;

public interface CompleteTodoUseCase {

    Todo completeTodo(Long id);
}
