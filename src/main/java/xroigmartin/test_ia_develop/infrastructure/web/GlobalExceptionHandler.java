package xroigmartin.test_ia_develop.infrastructure.web;

import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import xroigmartin.test_ia_develop.domain.model.TodoAlreadyCompletedException;
import xroigmartin.test_ia_develop.domain.model.TodoNotFoundException;

import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(TodoNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> handleTodoNotFound(TodoNotFoundException ex) {
        return Map.of("error", ex.getMessage());
    }

    @ExceptionHandler(TodoAlreadyCompletedException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> handleTodoAlreadyCompleted(TodoAlreadyCompletedException ex) {
        return Map.of("error", ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> handleValidation(MethodArgumentNotValidException ex) {
        var errors = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        FieldError::getDefaultMessage,
                        (first, second) -> first
                ));
        return Map.of("errors", errors);
    }
}
