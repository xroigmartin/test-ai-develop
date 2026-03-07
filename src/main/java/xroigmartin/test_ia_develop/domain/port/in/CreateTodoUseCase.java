package xroigmartin.test_ia_develop.domain.port.in;

import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.port.in.command.CreateTodoCommand;

public interface CreateTodoUseCase {
    Todo execute(CreateTodoCommand command);
}
