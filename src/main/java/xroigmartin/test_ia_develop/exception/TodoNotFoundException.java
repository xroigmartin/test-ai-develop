package xroigmartin.test_ia_develop.exception;

public class TodoNotFoundException extends RuntimeException {

    public TodoNotFoundException(Long id) {
        super("Todo no encontrado con id: " + id);
    }
}
