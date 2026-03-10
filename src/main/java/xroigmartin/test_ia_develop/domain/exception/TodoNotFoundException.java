package xroigmartin.test_ia_develop.domain.exception;

import xroigmartin.test_ia_develop.domain.model.TodoId;

public class TodoNotFoundException extends BaseException {

    public TodoNotFoundException(TodoId id) {
        super("Todo not found with id: " + id.value(), "TODO_NOT_FOUND");
    }
}
