package xroigmartin.test_ia_develop.domain.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class InvalidTodoTitleExceptionTest {

    @Test
    void should_create_exception_with_correct_message_and_error_code() {
        var exception = new InvalidTodoTitleException("title cannot be blank");

        assertThat(exception.getMessage()).contains("title cannot be blank");
        assertThat(exception.getErrorCode()).isEqualTo("INVALID_TODO_TITLE");
    }

    @Test
    void should_extend_base_exception() {
        var exception = new InvalidTodoTitleException("test reason");

        assertThat(exception).isInstanceOf(BaseException.class);
    }
}
