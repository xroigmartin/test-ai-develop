package xroigmartin.test_ia_develop.domain.exception;

import org.junit.jupiter.api.Test;
import xroigmartin.test_ia_develop.domain.model.TodoId;

import static org.assertj.core.api.Assertions.*;

class TodoNotFoundExceptionTest {

    @Test
    void should_create_exception_with_correct_message_and_error_code() {
        var id = TodoId.of("abc-123");
        var exception = new TodoNotFoundException(id);

        assertThat(exception.getMessage()).contains("abc-123");
        assertThat(exception.getErrorCode()).isEqualTo("TODO_NOT_FOUND");
    }

    @Test
    void should_extend_base_exception() {
        var exception = new TodoNotFoundException(TodoId.of("any-id"));

        assertThat(exception).isInstanceOf(BaseException.class);
    }
}
