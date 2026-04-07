package xroigmartin.test_ia_develop.domain.exception;

public class TodoAlreadyCompletedException extends RuntimeException {

    public TodoAlreadyCompletedException(Long id) {
        super("Todo is already completed with id: " + id);
    }
}
