package xroigmartin.test_ia_develop.domain.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class BaseExceptionTest {

    private static class TestException extends BaseException {
        TestException(String message, String errorCode) {
            super(message, errorCode);
        }

        TestException(String message, String errorCode, Throwable cause) {
            super(message, errorCode, cause);
        }
    }

    @Test
    void should_create_exception_with_message_and_error_code() {
        var exception = new TestException("mensaje de error", "TEST_ERROR");

        assertThat(exception.getMessage()).isEqualTo("mensaje de error");
        assertThat(exception.getErrorCode()).isEqualTo("TEST_ERROR");
    }

    @Test
    void should_create_exception_with_cause() {
        var cause = new RuntimeException("causa original");
        var exception = new TestException("mensaje de error", "TEST_ERROR", cause);

        assertThat(exception.getMessage()).isEqualTo("mensaje de error");
        assertThat(exception.getErrorCode()).isEqualTo("TEST_ERROR");
        assertThat(exception.getCause()).isEqualTo(cause);
    }
}
