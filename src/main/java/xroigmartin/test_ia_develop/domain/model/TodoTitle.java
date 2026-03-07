package xroigmartin.test_ia_develop.domain.model;

import xroigmartin.test_ia_develop.domain.exception.InvalidTodoTitleException;

public record TodoTitle(String value) {

    public static final int MAX_LENGTH = 100;

    public TodoTitle {
        if (value == null || value.isBlank()) {
            throw new InvalidTodoTitleException("Title cannot be blank");
        }
        if (value.length() > MAX_LENGTH) {
            throw new InvalidTodoTitleException("Title cannot exceed " + MAX_LENGTH + " characters");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
