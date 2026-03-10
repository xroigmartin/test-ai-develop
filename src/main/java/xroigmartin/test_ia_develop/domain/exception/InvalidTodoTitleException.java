package xroigmartin.test_ia_develop.domain.exception;

public class InvalidTodoTitleException extends BaseException {

    public InvalidTodoTitleException(String reason) {
        super("Invalid todo title: " + reason, "INVALID_TODO_TITLE");
    }
}
