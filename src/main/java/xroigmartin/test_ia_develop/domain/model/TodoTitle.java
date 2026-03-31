package xroigmartin.test_ia_develop.domain.model;

import java.util.Objects;

public record TodoTitle(String value) {

    public TodoTitle {
        Objects.requireNonNull(value, "title must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException("title must not be blank");
        }
        if (value.length() > 100) {
            throw new IllegalArgumentException("title must not exceed 100 characters");
        }
    }
}
