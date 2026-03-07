package xroigmartin.test_ia_develop.domain.exception;

public class InvalidTodoIdException extends DomainException {

    public InvalidTodoIdException(String id) {
        super("INVALID_TODO_ID", "Invalid Todo ID format: " + id);
    }
}
