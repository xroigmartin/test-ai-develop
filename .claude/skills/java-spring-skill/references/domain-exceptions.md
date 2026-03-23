# Domain Exceptions

## Pattern: One exception per domain concept

```java
// Place in the same package as the domain class — e.g. com.example.user
public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(Long id) {
        super("User not found: " + id);
    }
}

public class EmailAlreadyExistsException extends RuntimeException {
    public EmailAlreadyExistsException(String email) {
        super("Email already registered: " + email);
    }
}

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(Long productId, int requested, int available) {
        super("Insufficient stock for product %d: requested %d, available %d"
            .formatted(productId, requested, available));
    }
}
```

---

## Base Exception (optional — use when sharing HTTP status logic)

Only introduce a base class if you have 5+ domain exceptions that share common behaviour.

⚠️ **Tradeoff**: carrying `HttpStatus` in the domain exception couples the domain layer to Spring Web.
Acceptable in most Spring Boot applications; avoid it if you plan to reuse the domain in non-HTTP contexts.

```java
public abstract class DomainException extends RuntimeException {
    private final HttpStatus status;

    protected DomainException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() { return status; }
}

// Exceptions self-declare their HTTP status
public class UserNotFoundException extends DomainException {
    public UserNotFoundException(Long id) {
        super("User not found: " + id, HttpStatus.NOT_FOUND);
    }
}

public class EmailAlreadyExistsException extends DomainException {
    public EmailAlreadyExistsException(String email) {
        super("Email already registered: " + email, HttpStatus.CONFLICT);
    }
}

// Handler becomes generic — one handler covers all domain exceptions
@ExceptionHandler(DomainException.class)
public ResponseEntity<ErrorResponse> handleDomain(DomainException ex) {
    return ResponseEntity.status(ex.getStatus()).body(new ErrorResponse(ex.getMessage()));
}
```

---

## Registration in GlobalExceptionHandler

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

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

    @ExceptionHandler(InsufficientStockException.class)
    public ResponseEntity<ErrorResponse> handleInsufficientStock(InsufficientStockException ex) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
            .body(new ErrorResponse(ex.getMessage()));
    }

    // Catch-all for unexpected exceptions — never expose internal details
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex) {
        log.error("Unexpected error", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(new ErrorResponse("An unexpected error occurred"));
    }
}

public record ErrorResponse(String message) {}
```

---

## HTTP Status by Exception Type

| Exception | HTTP Status |
|---|---|
| Entity not found | `404 NOT_FOUND` |
| Duplicate / conflict (email, slug) | `409 CONFLICT` |
| Business rule violation | `422 UNPROCESSABLE_ENTITY` |
| Invalid input / validation | `400 BAD_REQUEST` |
| Unauthorized action | `403 FORBIDDEN` |
| Unexpected error | `500 INTERNAL_SERVER_ERROR` |

---

## ❌ Anti-patterns

```java
// ❌ Reusing generic RuntimeException — loses semantic meaning
throw new RuntimeException("User not found");

// ❌ Throwing checked exceptions from service — forces callers to handle
public UserResponse findById(Long id) throws UserNotFoundException { ... }

// ❌ Placing exceptions in a flat global package disconnected from domain
// com.example.exceptions.UserNotFoundException — wrong
// com.example.user.UserNotFoundException — correct

// ❌ Leaking stack trace in response
return ResponseEntity.status(500).body(e.getMessage()); // may expose internals
```
