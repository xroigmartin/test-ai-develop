# Services

## Structure: Interface + Implementation

```java
// Interface — defines the contract
public interface UserService {
    UserResponse create(CreateUserRequest request);
    UserResponse findById(Long id);
    Page<UserResponse> findAll(Pageable pageable);
    UserResponse update(Long id, UpdateUserRequest request);
    void delete(Long id);
}

// Implementation
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    @Transactional
    public UserResponse create(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException(request.email());
        }
        User user = User.builder()
            .name(request.name())
            .email(request.email())
            .build();
        return toResponse(userRepository.save(user));
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse findById(Long id) {
        return userRepository.findById(id)
            .map(this::toResponse)
            .orElseThrow(() -> new UserNotFoundException(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserResponse> findAll(Pageable pageable) {
        return userRepository.findAll(pageable).map(this::toResponse);
    }

    @Override
    @Transactional
    public UserResponse update(Long id, UpdateUserRequest request) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new UserNotFoundException(id));
        user.setName(request.name());
        return toResponse(user); // no need to call save() — dirty checking handles it
    }

    @Override
    @Transactional
    public void delete(Long id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new UserNotFoundException(id));
        userRepository.delete(user); // single query — avoids existsById + deleteById double-trip
    }

    // Private mapper — or use MapStruct if mappings are complex
    private UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getCreatedAt());
    }
}
```

---

## @Transactional Rules

| Scenario | Annotation |
|---|---|
| Write operation (save, update, delete) | `@Transactional` |
| Read-only query | `@Transactional(readOnly = true)` |
| Audit / notification that must persist independently | `@Transactional(propagation = Propagation.REQUIRES_NEW)` — see `references/transactions.md` |
| Never: external HTTP/email calls | Do not call them inside a transaction — publish an event instead |

```java
// readOnly = true enables Hibernate optimizations (no dirty check, no flush)
// Always use it on reads — it's not just documentation

// ❌ Missing readOnly on reads — wastes performance
@Transactional
public UserResponse findById(Long id) { ... }

// ✅
@Transactional(readOnly = true)
public UserResponse findById(Long id) { ... }
```

---

## Avoiding LazyInitializationException

```java
// ❌ Accessing lazy collection outside transaction
User user = userService.findById(id);
user.getOrders().size(); // LazyInitializationException — transaction is closed

// ✅ Option 1: fetch in repository with JOIN FETCH
@Query("SELECT u FROM User u LEFT JOIN FETCH u.orders WHERE u.id = :id")
Optional<User> findByIdWithOrders(@Param("id") Long id);

// ✅ Option 2: use @Transactional(readOnly = true) on the service method
// and access the collection inside the transaction before mapping

// ✅ Option 3: use a projection/DTO query — fetch only what you need
```

---

## ❌ Anti-patterns

```java
// ❌ No interface — breaks testability and Spring AOP proxying
@Service
public class UserService { ... } // no interface

// ❌ Business logic in constructor or field initializer
@Service
public class UserServiceImpl implements UserService {
    private final List<User> cache = userRepository.findAll(); // NPE — repo not injected yet
}

// ❌ Returning entity from service
public User findById(Long id) { ... } // always map to DTO

// ❌ @Transactional on private methods — Spring AOP cannot proxy them
@Transactional
private void internalUpdate(User user) { ... } // silently ignored
```
