package xroigmartin.test_ia_develop.domain.exception;

public class InvalidTodoTitleException extends DomainException {

    public InvalidTodoTitleException(String message) {
        super("INVALID_TODO_TITLE", message);
    }
}
