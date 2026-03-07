package xroigmartin.test_ia_develop.domain.exception;

public class TodoAlreadyCompletedException extends DomainException {

    public TodoAlreadyCompletedException(String id) {
        super("TODO_ALREADY_COMPLETED", "Todo is already completed with id: " + id);
    }
}
