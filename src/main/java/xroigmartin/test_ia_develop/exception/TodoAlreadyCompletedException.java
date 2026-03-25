package xroigmartin.test_ia_develop.exception;

public class TodoAlreadyCompletedException extends RuntimeException {

    public TodoAlreadyCompletedException(Long id) {
        super("El todo con id " + id + " ya está completado");
    }
}
