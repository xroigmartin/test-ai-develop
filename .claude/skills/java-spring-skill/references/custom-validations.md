# Custom Validations

## Pattern: Annotation + ConstraintValidator

```java
// 1. Define the annotation
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = UniqueEmailValidator.class)
public @interface UniqueEmail {
    String message() default "Email already registered";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}

// 2. Implement the validator
@Component
@RequiredArgsConstructor
public class UniqueEmailValidator implements ConstraintValidator<UniqueEmail, String> {

    private final UserRepository userRepository;

    @Override
    public boolean isValid(String email, ConstraintValidatorContext context) {
        if (email == null) return true; // let @NotBlank handle nulls — single responsibility
        return !userRepository.existsByEmail(email);
    }
}

// 3. Apply on record field
public record CreateUserRequest(
    @NotBlank String name,
    @Email @UniqueEmail String email
) {}
```

---

## Class-Level Validation (cross-field)

Use when the constraint involves multiple fields of the same object:

```java
// Annotation targeting the class
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = PasswordMatchValidator.class)
public @interface PasswordMatch {
    String message() default "Passwords do not match";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}

// Validator receives the whole object
public class PasswordMatchValidator implements ConstraintValidator<PasswordMatch, ChangePasswordRequest> {

    @Override
    public boolean isValid(ChangePasswordRequest request, ConstraintValidatorContext context) {
        if (request.password() == null || request.confirmPassword() == null) return true;
        return request.password().equals(request.confirmPassword());
    }
}

// Apply on the record
@PasswordMatch
public record ChangePasswordRequest(
    @NotBlank String currentPassword,
    @NotBlank @Size(min = 8) String password,
    @NotBlank String confirmPassword
) {}
```

---

## Custom Error Message with Field Reference

```java
@Component
public class PasswordMatchValidator implements ConstraintValidator<PasswordMatch, ChangePasswordRequest> {

    @Override
    public boolean isValid(ChangePasswordRequest request, ConstraintValidatorContext context) {
        if (request.password().equals(request.confirmPassword())) return true;

        // Point the error to a specific field instead of the class level
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate("Passwords do not match")
            .addPropertyNode("confirmPassword")
            .addConstraintViolation();
        return false;
    }
}
```

---

## Common Custom Validators

```java
// Enum value validator
@Constraint(validatedBy = EnumValueValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidEnum {
    Class<? extends Enum<?>> enumClass();
    String message() default "Invalid value";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}

public class EnumValueValidator implements ConstraintValidator<ValidEnum, String> {

    private Set<String> validValues;

    @Override
    public void initialize(ValidEnum annotation) {
        validValues = Arrays.stream(annotation.enumClass().getEnumConstants())
            .map(Enum::name)
            .collect(Collectors.toSet());
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return value == null || validValues.contains(value.toUpperCase());
    }
}

// Usage
public record UpdateUserRequest(
    @NotBlank String name,
    @ValidEnum(enumClass = Role.class) String role
) {}
```

---

## ❌ Anti-patterns

```java
// ❌ Validating in service instead of using @Valid — misses declarative intent
public UserResponse create(CreateUserRequest request) {
    if (request.email() == null || !request.email().contains("@")) {
        throw new IllegalArgumentException("Invalid email");
    }
}

// ❌ Validator with business logic beyond the constraint
public boolean isValid(String email, ConstraintValidatorContext ctx) {
    User user = userRepository.findByEmail(email).orElse(null);
    if (user != null) {
        sendAlertEmail(user); // side effect in validator — never do this
        return false;
    }
    return true;
}

// ❌ Not delegating null handling — duplicates @NotNull / @NotBlank responsibility
public boolean isValid(String value, ConstraintValidatorContext ctx) {
    if (value == null) return false; // wrong — let @NotNull handle this
    ...
}
```
