package xroigmartin.test_ia_develop.domain.model;

import org.junit.jupiter.api.Test;
import xroigmartin.test_ia_develop.domain.exception.InvalidTodoIdException;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TodoIdTest {

    @Test
    void should_create_TodoId_from_valid_uuid_string() {
        var id = UUID.randomUUID();
        var todoId = TodoId.of(id.toString());
        assertThat(todoId.value()).isEqualTo(id);
    }

    @Test
    void should_throw_InvalidTodoIdException_when_id_format_is_invalid() {
        assertThatThrownBy(() -> TodoId.of("not-a-uuid"))
                .isInstanceOf(InvalidTodoIdException.class)
                .hasMessageContaining("not-a-uuid");
    }

    @Test
    void should_throw_InvalidTodoIdException_when_id_is_empty() {
        assertThatThrownBy(() -> TodoId.of(""))
                .isInstanceOf(InvalidTodoIdException.class);
    }

    @Test
    void should_throw_InvalidTodoIdException_when_id_is_malformed() {
        assertThatThrownBy(() -> TodoId.of("123-abc-xyz"))
                .isInstanceOf(InvalidTodoIdException.class);
    }
}
