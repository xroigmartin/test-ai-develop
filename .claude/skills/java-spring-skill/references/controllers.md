# Controllers

## Structure

```java
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping
    public ResponseEntity<UserResponse> create(@Valid @RequestBody CreateUserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.create(request));
    }

    @GetMapping
    public ResponseEntity<Page<UserResponse>> findAll(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(userService.findAll(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request) {
        return ResponseEntity.ok(userService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        userService.delete(id);
    }
}
```

---

## HTTP Status by Operation

| Operation | Status |
|---|---|
| POST (create) | `201 CREATED` |
| GET (find) | `200 OK` |
| PUT / PATCH (update) | `200 OK` |
| DELETE | `204 NO_CONTENT` |
| Not found | `404 NOT_FOUND` — thrown from service, handled by `GlobalExceptionHandler` |
| Validation error | `400 BAD_REQUEST` — handled by `GlobalExceptionHandler` |
| Conflict | `409 CONFLICT` — e.g. duplicate email |

---

## Query Parameters

```java
// ✅ Explicit @RequestParam with defaults — never rely on implicit binding for optional params
@GetMapping("/search")
public ResponseEntity<List<UserResponse>> search(
        @RequestParam(required = false) String name,
        @RequestParam(required = false) String role,
        @RequestParam(defaultValue = "true") boolean active) {
    return ResponseEntity.ok(userService.search(name, role, active));
}
```

---

## ❌ Anti-patterns

```java
// ❌ Never inject repository directly into controller
@RequiredArgsConstructor
public class UserController {
    private final UserRepository userRepository; // wrong — always go through service
}

// ❌ Never put business logic in controller
@PostMapping
public ResponseEntity<UserResponse> create(@RequestBody CreateUserRequest request) {
    if (userRepository.existsByEmail(request.email())) { // wrong layer
        throw new RuntimeException("exists");
    }
    ...
}

// ❌ Never return raw entity from controller
public ResponseEntity<User> findById(@PathVariable Long id) { ... }

// ❌ Never swallow HTTP status — always be explicit
return ResponseEntity.ok().build(); // ambiguous on create — use CREATED
```
