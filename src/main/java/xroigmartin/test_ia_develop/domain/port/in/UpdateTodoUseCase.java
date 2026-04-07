package xroigmartin.test_ia_develop.domain.port.in;

import xroigmartin.test_ia_develop.domain.model.Todo;

public interface UpdateTodoUseCase {
    Todo update(Long id, String title, String description);
}
