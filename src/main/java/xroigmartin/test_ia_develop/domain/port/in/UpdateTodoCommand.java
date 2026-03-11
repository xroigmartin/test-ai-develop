package xroigmartin.test_ia_develop.domain.port.in;

import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.domain.model.TodoTitle;

public record UpdateTodoCommand(TodoId id, TodoTitle title, String description) {
}
