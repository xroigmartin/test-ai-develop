package xroigmartin.test_ia_develop.domain.model;

import xroigmartin.test_ia_develop.domain.exception.InvalidTodoTitleException;

public record TodoTitle(String value) {

    public TodoTitle {
        if (value == null || value.isBlank()) {
            throw new InvalidTodoTitleException("title cannot be blank");
        }
        if (value.length() > 100) {
            throw new InvalidTodoTitleException("title cannot exceed 100 characters");
        }
    }

    public static TodoTitle of(String value) {
        return new TodoTitle(value);
    }
}
