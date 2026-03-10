package xroigmartin.test_ia_develop.domain.exception;

import xroigmartin.test_ia_develop.domain.model.TodoId;

public class TodoAlreadyCompletedException extends BaseException {

    public TodoAlreadyCompletedException(TodoId id) {
        super("Todo already completed with id: " + id.value(), "TODO_ALREADY_COMPLETED");
    }
}
