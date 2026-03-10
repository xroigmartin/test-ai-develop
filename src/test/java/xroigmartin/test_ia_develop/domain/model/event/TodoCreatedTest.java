package xroigmartin.test_ia_develop.domain.model.event;

import org.junit.jupiter.api.Test;
import xroigmartin.test_ia_develop.domain.model.TodoId;

import static org.assertj.core.api.Assertions.*;

class TodoCreatedTest {

    @Test
    void should_create_event_with_todo_id_and_occurred_at() {
        var id = TodoId.newId();

        var event = TodoCreated.of(id);

        assertThat(event.todoId()).isEqualTo(id);
        assertThat(event.occurredAt()).isNotNull();
    }

    @Test
    void should_create_event_directly_with_constructor() {
        var id = TodoId.newId();
        var now = java.time.Instant.now();

        var event = new TodoCreated(id, now);

        assertThat(event.todoId()).isEqualTo(id);
        assertThat(event.occurredAt()).isEqualTo(now);
    }
}
