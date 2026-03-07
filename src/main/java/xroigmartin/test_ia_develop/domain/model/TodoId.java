package xroigmartin.test_ia_develop.domain.model;

import xroigmartin.test_ia_develop.domain.exception.InvalidTodoIdException;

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
        try {
            return new TodoId(UUID.fromString(value));
        } catch (IllegalArgumentException e) {
            throw new InvalidTodoIdException(value);
        }
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
