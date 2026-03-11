package xroigmartin.test_ia_develop.infrastructure.web.exception;

import org.junit.jupiter.api.Test;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import xroigmartin.test_ia_develop.domain.exception.TodoAlreadyCompletedException;
import xroigmartin.test_ia_develop.domain.exception.TodoNotFoundException;
import xroigmartin.test_ia_develop.domain.model.TodoId;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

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

    @Test
    void should_handle_validation_exception_with_400_and_error_code() {
        var ex = mock(MethodArgumentNotValidException.class);
        var bindingResult = mock(BindingResult.class);
        var fieldError = new FieldError("createTodoRequest", "title", "must not be blank");
        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));

        var response = handler.handleMethodArgumentNotValidException(ex);

        assertThat(response.getStatusCode().value()).isEqualTo(400);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getProperties()).containsKey("errorCode");
        assertThat(response.getBody().getProperties().get("errorCode")).isEqualTo("VALIDATION_ERROR");
        assertThat(response.getBody().getProperties()).containsKey("errors");
    }

    @Test
    @SuppressWarnings("unchecked")
    void should_include_field_errors_in_validation_response() {
        var ex = mock(MethodArgumentNotValidException.class);
        var bindingResult = mock(BindingResult.class);
        var fieldError = new FieldError("createTodoRequest", "title", "must not be blank");
        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));

        var response = handler.handleMethodArgumentNotValidException(ex);

        var errors = (List<Map<String, String>>) response.getBody().getProperties().get("errors");
        assertThat(errors).hasSize(1);
        assertThat(errors.get(0).get("field")).isEqualTo("title");
        assertThat(errors.get(0).get("message")).isEqualTo("must not be blank");
    }
}
