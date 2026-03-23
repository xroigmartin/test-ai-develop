# DTOs and Data Classes

## Rule: record for immutable, Lombok for mutable

| Type | Use |
|---|---|
| Request / Response | `record` |
| Event / Value Object | `record` |
| Config properties | `record` |
| JPA Entity | Lombok `@Data @Builder` |
| Class with optional/builder fields | Lombok `@Data @Builder` |

---

## Records — Requests and Responses

```java
// Simple request with validation
public record CreateUserRequest(
    @NotBlank(message = "Name is required") String name,
    @Email(message = "Invalid email format")
    @NotBlank(message = "Email is required") String email,
    @NotNull Role role
) {}

// Nested request
public record CreateOrderRequest(
    @NotNull Long userId,
    @NotEmpty List<@Valid OrderLineRequest> lines
) {}

public record OrderLineRequest(
    @NotNull Long productId,
    @Min(1) int quantity
) {}

// Response — never expose internal IDs or sensitive fields directly
public record UserResponse(
    Long id,
    String name,
    String email,
    Role role,
    LocalDateTime createdAt
) {}

// Paginated response metadata is handled by Spring's Page<T> wrapper — no custom wrapper needed
```

---

## Records — Value Objects

```java
// Encapsulate domain concepts
public record Money(BigDecimal amount, Currency currency) {
    // Compact constructor for validation
    public Money {
        if (amount.compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("Amount cannot be negative");
    }
}

public record Email(String value) {
    public Email {
        if (value == null || !value.contains("@"))
            throw new IllegalArgumentException("Invalid email: " + value);
        value = value.toLowerCase().trim();
    }
}
```

---

## Records — Config Properties

```java
// Bind with @ConfigurationProperties — always use record
@ConfigurationProperties(prefix = "app.mail")
public record MailProperties(
    String host,
    int port,
    String username,
    String password,
    Duration timeout
) {}

// Register in @SpringBootApplication or a @Configuration class
@EnableConfigurationProperties(MailProperties.class)
```

---

## Lombok on Entities

```java
// ✅ Correct Lombok usage on mutable entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String email;
}

// ✅ Builder usage
User user = User.builder()
    .name("Alice")
    .email("alice@example.com")
    .build();
```

---

## ❌ Anti-patterns

```java
// ❌ Never use class + manual boilerplate for DTOs
public class CreateUserRequest {
    private String name;
    private String email;
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    // ...
}

// ❌ Never expose JPA entities as API responses
@GetMapping("/{id}")
public ResponseEntity<User> findById(@PathVariable Long id) { ... } // exposes entity

// ❌ Never use @Data on entities without @NoArgsConstructor — JPA requires no-arg constructor
@Data
@Entity
public class User { ... } // missing @NoArgsConstructor — will fail at runtime
```
