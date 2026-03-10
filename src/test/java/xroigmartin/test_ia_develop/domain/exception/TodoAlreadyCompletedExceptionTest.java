package xroigmartin.test_ia_develop.domain.exception;

import org.junit.jupiter.api.Test;
import xroigmartin.test_ia_develop.domain.model.TodoId;

import static org.assertj.core.api.Assertions.*;

class TodoAlreadyCompletedExceptionTest {

    @Test
    void should_create_exception_with_correct_message_and_error_code() {
        var id = TodoId.of("abc-123");
        var exception = new TodoAlreadyCompletedException(id);

        assertThat(exception.getMessage()).contains("abc-123");
        assertThat(exception.getErrorCode()).isEqualTo("TODO_ALREADY_COMPLETED");
    }

    @Test
    void should_extend_base_exception() {
        var exception = new TodoAlreadyCompletedException(TodoId.of("any-id"));

        assertThat(exception).isInstanceOf(BaseException.class);
    }
}
