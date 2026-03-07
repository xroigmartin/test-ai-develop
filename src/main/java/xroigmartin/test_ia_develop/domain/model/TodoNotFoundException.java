package xroigmartin.test_ia_develop.domain.model;

public class TodoNotFoundException extends RuntimeException {

    public TodoNotFoundException(TodoId id) {
        super("Todo no encontrado con id: " + id.value());
    }
}
