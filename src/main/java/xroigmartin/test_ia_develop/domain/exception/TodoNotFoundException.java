package xroigmartin.test_ia_develop.domain.exception;

public class TodoNotFoundException extends DomainException {

    public TodoNotFoundException(String id) {
        super("TODO_NOT_FOUND", "Todo not found with id: " + id);
    }
}
