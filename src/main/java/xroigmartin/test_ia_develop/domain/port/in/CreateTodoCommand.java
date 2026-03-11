package xroigmartin.test_ia_develop.domain.port.in;

import xroigmartin.test_ia_develop.domain.model.TodoTitle;

public record CreateTodoCommand(TodoTitle title, String description) {
}
