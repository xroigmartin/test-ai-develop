package xroigmartin.test_ia_develop.infrastructure.web;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.domain.model.TodoNotFoundException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void should_return_404_with_problem_detail_when_todo_not_found() {
        var id = TodoId.generate();
        var ex = new TodoNotFoundException(id);

        var response = handler.handleTodoNotFound(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getTitle()).isEqualTo("Todo no encontrado");
        assertThat(response.getBody().getDetail()).contains(id.value().toString());
    }

    @Test
    void should_return_400_with_problem_detail_when_illegal_argument() {
        var ex = new IllegalArgumentException("El título no puede estar vacío");

        var response = handler.handleIllegalArgument(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getTitle()).isEqualTo("Petición inválida");
        assertThat(response.getBody().getDetail()).isEqualTo("El título no puede estar vacío");
    }

    @Test
    void should_return_400_with_errors_list_when_validation_fails() {
        var bindingResult = mock(BindingResult.class);
        var fieldError = new FieldError("createTodoRequest", "title", "El título es obligatorio");
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));

        var ex = mock(MethodArgumentNotValidException.class);
        when(ex.getBindingResult()).thenReturn(bindingResult);

        var response = handler.handleValidation(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getTitle()).isEqualTo("Error de validación");
        assertThat(response.getBody().getDetail()).isEqualTo("Datos de entrada inválidos");

        @SuppressWarnings("unchecked")
        var errors = (List<String>) response.getBody().getProperties().get("errors");
        assertThat(errors).hasSize(1);
        assertThat(errors.get(0)).isEqualTo("title: El título es obligatorio");
    }

    @Test
    void should_include_all_field_errors_when_multiple_violations() {
        var bindingResult = mock(BindingResult.class);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(
                new FieldError("request", "title", "El título es obligatorio"),
                new FieldError("request", "title", "El título no puede superar 100 caracteres")
        ));

        var ex = mock(MethodArgumentNotValidException.class);
        when(ex.getBindingResult()).thenReturn(bindingResult);

        var response = handler.handleValidation(ex);

        @SuppressWarnings("unchecked")
        var errors = (List<String>) response.getBody().getProperties().get("errors");
        assertThat(errors).hasSize(2);
    }
}
