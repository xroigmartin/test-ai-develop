package xroigmartin.test_ia_develop.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TodoNotFoundExceptionTest {

    @Test
    void should_create_exception_with_correct_message() {
        var exception = new TodoNotFoundException(42L);

        assertThat(exception.getMessage()).contains("42");
        assertThat(exception).isInstanceOf(RuntimeException.class);
    }
}
