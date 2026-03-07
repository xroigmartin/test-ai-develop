package xroigmartin.test_ia_develop.domain.model;

import java.util.Objects;
import java.util.UUID;

public record TodoId(UUID value) {

    public TodoId {
        Objects.requireNonNull(value, "El id no puede ser nulo");
    }

    public static TodoId generate() {
        return new TodoId(UUID.randomUUID());
    }
}
