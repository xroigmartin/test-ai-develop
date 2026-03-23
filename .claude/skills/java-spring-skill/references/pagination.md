# Pagination

## Full Stack Pattern

```java
// Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Page<User> findByActive(boolean active, Pageable pageable);
    Page<User> findByRoleAndActive(Role role, boolean active, Pageable pageable);
}

// Service interface
public interface UserService {
    Page<UserResponse> findAll(Pageable pageable);
    Page<UserResponse> findByRole(Role role, Pageable pageable);
}

// Service implementation
@Override
@Transactional(readOnly = true)
public Page<UserResponse> findAll(Pageable pageable) {
    return userRepository.findAll(pageable).map(this::toResponse);
}

// Controller
@GetMapping
public ResponseEntity<Page<UserResponse>> findAll(
        @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
        Pageable pageable) {
    return ResponseEntity.ok(userService.findAll(pageable));
}
```

Client calls: `GET /api/v1/users?page=0&size=10&sort=name,asc`

---

## Page<T> vs Slice<T>

| | `Page<T>` | `Slice<T>` |
|---|---|---|
| Total count query | ✅ Yes | ❌ No |
| Use when | Table with pagination UI (total pages shown) | Infinite scroll / "load more" |
| Performance | Slightly slower (2 queries) | Faster (1 query) |

```java
// Slice — no count query, just hasNext()
Slice<User> findByActive(boolean active, Pageable pageable);

// Controller returning Slice
@GetMapping("/feed")
public ResponseEntity<SliceResponse<UserResponse>> feed(
        @PageableDefault(size = 20) Pageable pageable) {
    Slice<UserResponse> slice = userService.findFeed(pageable);
    return ResponseEntity.ok(new SliceResponse<>(
        slice.getContent(),
        slice.hasNext(),
        slice.getNumber()
    ));
}

public record SliceResponse<T>(List<T> content, boolean hasNext, int page) {}
```

---

## Sorting

```java
// Allow sorting on specific fields only — avoid exposing internal column names
@GetMapping
public ResponseEntity<Page<UserResponse>> findAll(
        @RequestParam(defaultValue = "createdAt") String sortBy,
        @RequestParam(defaultValue = "DESC") String direction,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size) {

    Set<String> allowedFields = Set.of("name", "email", "createdAt");
    if (!allowedFields.contains(sortBy)) throw new IllegalArgumentException("Invalid sort field");

    Pageable pageable = PageRequest.of(page, size,
        Sort.by(Sort.Direction.fromString(direction), sortBy));

    return ResponseEntity.ok(userService.findAll(pageable));
}
```

---

## ❌ Anti-patterns

```java
// ❌ Never construct PageRequest in controller without validation
Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy)); // sortBy from user = SQL injection risk

// ❌ Never load all records then paginate in memory
List<User> all = userRepository.findAll();
return all.subList(page * size, Math.min((page + 1) * size, all.size())); // defeats the purpose

// ❌ Never return Page<Entity> from controller — always map to DTO first
return ResponseEntity.ok(userRepository.findAll(pageable)); // exposes entity
```
