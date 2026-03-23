# Error Handling

## GlobalExceptionHandler — Full Example

```java
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Domain exceptions — one handler per exception type
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleUserNotFound(UserNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(new ErrorResponse(ex.getMessage()));
    }

    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleEmailExists(EmailAlreadyExistsException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
            .body(new ErrorResponse(ex.getMessage()));
    }

    // @Valid / @Validated failures on @RequestBody
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = ex.getBindingResult().getFieldErrors().stream()
            .collect(Collectors.toMap(
                FieldError::getField,
                e -> e.getDefaultMessage() != null ? e.getDefaultMessage() : "Invalid value",
                (a, b) -> a // keep first error per field
            ));
        return ResponseEntity.badRequest().body(new ValidationErrorResponse("Validation failed", errors));
    }

    // @RequestParam / @PathVariable constraint violations
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(ConstraintViolationException ex) {
        String message = ex.getConstraintViolations().stream()
            .map(v -> v.getPropertyPath() + ": " + v.getMessage())
            .collect(Collectors.joining(", "));
        return ResponseEntity.badRequest().body(new ErrorResponse(message));
    }

    // Malformed JSON body
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadable(HttpMessageNotReadableException ex) {
        return ResponseEntity.badRequest().body(new ErrorResponse("Malformed request body"));
    }

    // Catch-all — never expose stack trace
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex) {
        log.error("Unexpected error: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(new ErrorResponse("An unexpected error occurred"));
    }
}
```

---

## Error Response Records

```java
// Simple error
public record ErrorResponse(String message) {}

// Validation error with field-level detail
public record ValidationErrorResponse(String message, Map<String, String> errors) {}
```

---

## ❌ Anti-patterns

```java
// ❌ Leaking exception details to the client
return ResponseEntity.status(500).body(new ErrorResponse(ex.getMessage()));
// ex.getMessage() may expose SQL, class names, or internal state

// ❌ try/catch inside controller — GlobalExceptionHandler exists for this
@PostMapping
public ResponseEntity<UserResponse> create(@RequestBody CreateUserRequest req) {
    try {
        return ResponseEntity.ok(userService.create(req));
    } catch (EmailAlreadyExistsException e) {
        return ResponseEntity.status(409).body(null); // use the handler instead
    }
}

// ❌ Returning 200 for errors
return ResponseEntity.ok().body(new ErrorResponse("Something went wrong")); // wrong status

// ❌ Empty catch blocks
try {
    userService.delete(id);
} catch (Exception e) {
    // silently swallowed
}
```
