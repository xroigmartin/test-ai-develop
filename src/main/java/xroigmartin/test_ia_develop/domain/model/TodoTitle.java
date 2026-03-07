package xroigmartin.test_ia_develop.domain.model;

import java.util.Objects;

public record TodoTitle(String value) {

    public TodoTitle {
        Objects.requireNonNull(value, "El título no puede ser nulo");
        if (value.isBlank()) {
            throw new IllegalArgumentException("El título no puede estar vacío");
        }
        if (value.length() > 100) {
            throw new IllegalArgumentException("El título no puede superar 100 caracteres");
        }
    }
}
