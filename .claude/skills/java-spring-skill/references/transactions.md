# Transactions

## Base Rules

- `@Transactional` only on `public` methods — Spring AOP cannot proxy `private` or `protected`
- Declare `@Transactional` on the **implementation**, not the interface
- `readOnly = true` on all read methods — enables Hibernate flush skip and DB read replicas

---

## Propagation Behaviours

| Propagation | Behaviour | Use when |
|---|---|---|
| `REQUIRED` (default) | Joins existing tx or creates one | Standard service methods |
| `REQUIRES_NEW` | Suspends current tx, creates a new one | Audit logs, notifications — must persist even if outer tx rolls back |
| `SUPPORTS` | Joins tx if exists, runs without if not | Read-only helpers that may be called from inside or outside a tx |
| `NOT_SUPPORTED` | Suspends current tx, runs without one | Long operations that must not hold a tx open |
| `NEVER` | Throws if a tx is active | Sanity guard on methods that must never run in a tx |
| `MANDATORY` | Throws if no tx is active | Internal helpers that must always be called from within a tx |

---

## REQUIRES_NEW — Audit / Notification Pattern

```java
// Outer service — business operation
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final AuditService auditService;

    @Override
    @Transactional
    public OrderResponse create(CreateOrderRequest request) {
        Order order = orderRepository.save(toEntity(request));

        // AuditService runs in its own transaction — persists even if outer tx rolls back
        auditService.log("ORDER_CREATED", order.getId());

        return orderMapper.toResponse(order);
    }
}

// Inner service — independent transaction
@Service
@RequiredArgsConstructor
public class AuditServiceImpl implements AuditService {

    private final AuditLogRepository auditLogRepository;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void log(String event, Long entityId) {
        auditLogRepository.save(new AuditLog(event, entityId, LocalDateTime.now()));
    }
}
```

---

## Rollback Rules

Spring rolls back only on `RuntimeException` and `Error` by default.

```java
// ✅ Force rollback on a checked exception
@Transactional(rollbackFor = IOException.class)
public void processFile(MultipartFile file) throws IOException { ... }

// ✅ Prevent rollback on a specific runtime exception (rare — use with care)
@Transactional(noRollbackFor = OptimisticLockingFailureException.class)
public void tryUpdate(Long id) { ... }
```

---

## Self-Invocation Trap

Spring `@Transactional` works via AOP proxy — calling a `@Transactional` method from within the same class bypasses the proxy and the transaction.

```java
@Service
public class UserServiceImpl implements UserService {

    // ❌ Self-invocation — @Transactional on processInternal is IGNORED
    @Override
    public void create(CreateUserRequest request) {
        processInternal(request); // calls 'this.processInternal', not the proxy
    }

    @Transactional
    public void processInternal(CreateUserRequest request) { ... }
}

// ✅ Solution 1: move processInternal to a separate @Service bean
// ✅ Solution 2: inject the proxy via ApplicationContext (complex — prefer solution 1)
// ✅ Solution 3: annotate create() itself with @Transactional
```

---

## Avoiding LazyInitializationException

```java
// ❌ Accessing lazy collection after transaction closes
@Transactional(readOnly = true)
public OrderResponse findById(Long id) {
    Order order = orderRepository.findById(id).orElseThrow(...);
    return orderMapper.toResponse(order); // if mapper accesses order.getLines() — exception
}

// ✅ Option 1: JOIN FETCH in repository
@Query("SELECT o FROM Order o LEFT JOIN FETCH o.lines WHERE o.id = :id")
Optional<Order> findByIdWithLines(@Param("id") Long id);

// ✅ Option 2: keep transaction open until mapping is done (default if method is @Transactional)
// The mapper runs inside the transaction — lazy collections are accessible

// ✅ Option 3: use a DTO projection query — fetch exactly what the response needs
@Query("""
    SELECT new com.example.dto.OrderSummary(o.id, o.status, COUNT(l))
    FROM Order o LEFT JOIN o.lines l
    WHERE o.id = :id
    GROUP BY o.id, o.status
""")
Optional<OrderSummary> findSummaryById(@Param("id") Long id);
```

---

## ❌ Anti-patterns

```java
// ❌ @Transactional on private method — silently ignored by Spring AOP
@Transactional
private void saveInternal(User user) { ... }

// ❌ @Transactional on interface method — not reliable with all proxy strategies
public interface UserService {
    @Transactional  // put it on the implementation, not here
    UserResponse create(CreateUserRequest request);
}

// ❌ Long transactions holding DB connections during external calls
@Transactional
public void createAndNotify(CreateUserRequest request) {
    userRepository.save(toEntity(request));
    emailClient.sendWelcomeEmail(request.email()); // HTTP call inside transaction — holds connection
    // ✅ send email after transaction completes, e.g. via ApplicationEventPublisher
}

// ❌ Catching RuntimeException inside @Transactional without rethrowing — prevents rollback
@Transactional
public void update(Long id) {
    try {
        riskyOperation();
    } catch (RuntimeException e) {
        log.error("Failed", e); // tx won't roll back — exception was swallowed
    }
}
```
