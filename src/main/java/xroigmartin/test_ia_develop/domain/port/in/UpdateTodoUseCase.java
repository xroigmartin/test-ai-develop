package xroigmartin.test_ia_develop.domain.port.in;

import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.port.in.command.UpdateTodoCommand;

public interface UpdateTodoUseCase {
    Todo execute(UpdateTodoCommand command);
}
