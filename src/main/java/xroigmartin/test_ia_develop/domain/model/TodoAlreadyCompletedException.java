package xroigmartin.test_ia_develop.domain.model;

public class TodoAlreadyCompletedException extends RuntimeException {

    public TodoAlreadyCompletedException(String message) {
        super(message);
    }
}
