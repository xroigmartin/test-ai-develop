package xroigmartin.test_ia_develop.domain.port.in;

import xroigmartin.test_ia_develop.domain.model.TodoId;

public record UpdateTodoCommand(TodoId id, String title, String description) {
}
