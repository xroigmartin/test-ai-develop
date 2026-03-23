# Virtual Threads (Java 21 + Spring Boot 3.2+)

Virtual threads (Project Loom) eliminate the thread-per-request bottleneck for I/O-bound workloads.
Spring Boot 3.2+ supports them natively with a single config line.

---

## Enable Virtual Threads

```yaml
# application.yml — single line, no code changes needed
spring:
  threads:
    virtual:
      enabled: true
```

That's it. Spring Boot replaces Tomcat's platform thread executor with a virtual thread executor.
Every request is now handled on a virtual thread automatically.

---

## What Changes (and What Doesn't)

| Aspect | With virtual threads |
|---|---|
| Blocking I/O (DB, HTTP, file) | ✅ Cheap — virtual thread parks, carrier thread is freed |
| `@Async` methods | ✅ Auto-uses virtual threads when enabled |
| `@Transactional` | ✅ Works unchanged |
| `@Scheduled` tasks | ✅ Works unchanged |
| CPU-bound work | ⚠️ No benefit — virtual threads don't speed up computation |
| `synchronized` blocks with I/O inside | ⚠️ Causes pinning — see below |

---

## @Async with Virtual Threads

```java
// No custom Executor needed — Spring Boot uses virtual threads automatically
@Service
public class NotificationServiceImpl implements NotificationService {

    @Async
    public CompletableFuture<Void> sendWelcomeEmail(String email) {
        emailClient.send(email); // blocking I/O — fine on a virtual thread
        return CompletableFuture.completedFuture(null);
    }
}

// Enable @Async in a @Configuration
@EnableAsync
@Configuration
public class AsyncConfig { }
```

---

## Structured Concurrency (stable in Java 23+)

`StructuredTaskScope` was in preview in Java 21 and became stable in Java 23.
On Java 21, add `--enable-preview` to compiler and JVM args to use it.
On Java 23+, it works without any flags.

Use it to run parallel I/O calls with automatic cancellation and error propagation:

```java
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final UserService userService;
    private final OrderService orderService;
    private final ProductService productService;

    @Override
    public DashboardResponse getDashboard(Long userId) throws InterruptedException {
        try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {

            var userTask    = scope.fork(() -> userService.findById(userId));
            var ordersTask  = scope.fork(() -> orderService.findRecentByUser(userId));
            var productsTask = scope.fork(() -> productService.findRecommended(userId));

            scope.join().throwIfFailed(); // waits for all; cancels all if any fails

            return new DashboardResponse(
                userTask.get(),
                ordersTask.get(),
                productsTask.get()
            );
        }
    }
}
```

---

## Pinning — What to Avoid

Virtual threads are **pinned** to their carrier thread when they block inside a `synchronized` block or native method.
Pinning negates the benefit of virtual threads.

```java
// ❌ synchronized with blocking I/O inside — causes pinning
public synchronized UserResponse findById(Long id) {
    return userRepository.findById(id)  // DB call inside synchronized — pins carrier thread
        .map(userMapper::toResponse)
        .orElseThrow(() -> new UserNotFoundException(id));
}

// ✅ Use ReentrantLock instead of synchronized for I/O-bound critical sections
private final ReentrantLock lock = new ReentrantLock();

public UserResponse findById(Long id) {
    lock.lock();
    try {
        return userRepository.findById(id)
            .map(userMapper::toResponse)
            .orElseThrow(() -> new UserNotFoundException(id));
    } finally {
        lock.unlock();
    }
}

// ✅ Even better — avoid locking entirely for reads; use @Transactional(readOnly = true)
```

---

## Connection Pool Sizing

Virtual threads can create thousands of concurrent DB calls — pool size becomes the real bottleneck.

```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 50   # increase from default 10 when using virtual threads
      minimum-idle: 10
      connection-timeout: 3000
```

Tune based on DB capacity, not thread count — the goal is to avoid pool exhaustion under high concurrency.

---

## When to Use Virtual Threads vs @Async vs WebFlux

| Scenario | Recommendation |
|---|---|
| Standard Spring MVC REST API with DB/HTTP calls | ✅ Virtual threads — enable and forget |
| Fire-and-forget background tasks | ✅ `@Async` — auto-uses virtual threads |
| Fan-out parallel I/O with failure propagation | ✅ `StructuredTaskScope` |
| CPU-intensive processing (image, crypto, ML) | ❌ Use a dedicated `ForkJoinPool` or `ExecutorService` |
| Streaming / reactive pipelines already on WebFlux | ⚠️ Don't mix — stick with WebFlux |

---

## ❌ Anti-patterns

```java
// ❌ Creating virtual threads manually — Spring Boot manages this
Thread.ofVirtual().start(() -> userService.findById(id));

// ❌ Caching virtual thread locals — ThreadLocal is per-thread, works on virtual threads
// but very high cardinality (millions of virtual threads) can cause memory pressure.
// Prefer ScopedValue (Java 21+) for request-scoped data over ThreadLocal.

// ❌ Using virtual threads for CPU-bound loops — no benefit, may starve carrier threads
@Async
public void recalculateAll() {
    users.parallelStream()
        .forEach(u -> heavyCpuComputation(u)); // use ForkJoinPool for this
}

// ❌ Ignoring connection pool limits — 10k virtual threads hitting a pool of 10 = 9990 waiting
```
