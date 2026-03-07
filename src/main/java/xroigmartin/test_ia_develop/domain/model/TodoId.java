package xroigmartin.test_ia_develop.domain.model;

import java.util.Objects;
import java.util.UUID;

public record TodoId(UUID value) {

    public TodoId {
        Objects.requireNonNull(value, "TodoId value cannot be null");
    }

    public static TodoId generate() {
        return new TodoId(UUID.randomUUID());
    }

    public static TodoId of(String value) {
        return new TodoId(UUID.fromString(value));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
