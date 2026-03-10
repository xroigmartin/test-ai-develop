package xroigmartin.test_ia_develop.domain.model.event;

import xroigmartin.test_ia_develop.domain.model.TodoId;

import java.time.Instant;

public record TodoCreated(TodoId todoId, Instant occurredAt) {

    public static TodoCreated of(TodoId todoId) {
        return new TodoCreated(todoId, Instant.now());
    }
}
