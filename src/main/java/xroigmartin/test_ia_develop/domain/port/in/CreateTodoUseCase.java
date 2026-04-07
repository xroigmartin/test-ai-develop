package xroigmartin.test_ia_develop.domain.port.in;

import xroigmartin.test_ia_develop.domain.model.Todo;

public interface CreateTodoUseCase {
    Todo create(String title, String description);
}
