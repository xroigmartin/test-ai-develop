package xroigmartin.test_ia_develop.infrastructure.web.exception;

import org.junit.jupiter.api.Test;
import xroigmartin.test_ia_develop.domain.exception.TodoAlreadyCompletedException;
import xroigmartin.test_ia_develop.domain.exception.TodoNotFoundException;
import xroigmartin.test_ia_develop.domain.model.TodoId;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void should_handle_todo_not_found_with_404() {
        var id = TodoId.newId();
        var ex = new TodoNotFoundException(id);

        var response = handler.handleTodoNotFoundException(ex);

        assertThat(response.getStatusCode().value()).isEqualTo(404);
    }

    @Test
    void should_handle_todo_already_completed_with_409() {
        var id = TodoId.newId();
        var ex = new TodoAlreadyCompletedException(id);

        var response = handler.handleTodoAlreadyCompletedException(ex);

        assertThat(response.getStatusCode().value()).isEqualTo(409);
    }

    @Test
    void should_handle_generic_exception_with_500() {
        var ex = new RuntimeException("Unexpected error");

        var response = handler.handleGenericException(ex);

        assertThat(response.getStatusCode().value()).isEqualTo(500);
    }
}
