---
name: java-spring
description: >
  Style guide for Java 21 + Spring Boot 3.x code. Use this skill whenever writing,
  reviewing, or refactoring Java code in a Spring Boot project: REST controllers,
  services, repositories, DTOs, entities, configuration, pagination, domain exceptions,
  custom validations, or Spring profiles. Enforces modern Java idioms (records, Lombok,
  sealed classes, pattern matching) and Spring Boot 3.x best practices.
  Trigger on any Java/Spring coding task.
---

# Java 21 + Spring Boot 3.x — Style Guide

## Stack
- **Java 21** — use modern language features, no legacy workarounds
- **Spring Boot 3.x** — Jakarta EE namespace (`jakarta.*`), not `javax.*`
- **Lombok** — eliminate boilerplate; never write what Lombok can generate
- **Spring Data JPA** for persistence

---

## Model Selection

| Task | Model |
|---|---|
| Generate full layer (controller + service + repo + entity + DTOs) | `claude-opus-4-6` |
| Generate or refactor a single class | `claude-sonnet-4-6` |
| Add a method / fix a bug / add annotation | `claude-haiku-4-5-20251001` |
| Custom validator or domain exception | `claude-sonnet-4-6` |
| MapStruct mapper (new or update) | `claude-sonnet-4-6` |
| Transaction strategy / propagation design | `claude-opus-4-6` |
| `application.yml` snippet or profile config | `claude-haiku-4-5-20251001` |
| JPA / HikariCP configuration | `claude-haiku-4-5-20251001` |
| Review / audit code against this style guide | `claude-opus-4-6` |

---

## Rules by Layer

Before generating code for any layer, read the corresponding reference file.

### DTOs — `references/dtos.md`
- Use `record` for all immutable objects (requests, responses, events, config properties)
- Use Lombok (`@Data @Builder`) only on mutable classes (entities)
- Never write POJOs with manual getters/setters

### Controllers — `references/controllers.md`
- `@RestController` + `@RequestMapping("/api/v1/resource")`
- Constructor injection via `@RequiredArgsConstructor` — never `@Autowired` on fields
- Return `ResponseEntity<T>` with explicit HTTP status
- Validate with `@Valid` on `@RequestBody`

### Services — `references/services.md`
- Always `interface` + `@Service` implementation (`UserService` / `UserServiceImpl`)
- `@Transactional` on mutations, `@Transactional(readOnly = true)` on reads
- Never expose entities outside the service layer — map to DTOs before returning

### Repositories — `references/repositories.md`
- Extend `JpaRepository<Entity, ID>` — no `@Repository` annotation needed
- Spring Data method naming for simple queries; `@Query` (JPQL) for complex ones
- Never use `EntityManager` directly unless absolutely necessary

### Entities — `references/entities.md`
- Lombok: `@Data @Builder @NoArgsConstructor @AllArgsConstructor`
- `@Id` with `@GeneratedValue(strategy = GenerationType.IDENTITY)`
- Audit fields via `@CreatedDate` / `@LastModifiedDate` + `@EntityListeners(AuditingEntityListener.class)`

### Pagination — `references/pagination.md`
- `Pageable` in repository and service; `@PageableDefault` in controller
- `Page<T>` when client needs total count; `Slice<T>` for infinite scroll
- Never construct `PageRequest` manually in the controller

### Domain Exceptions — `references/domain-exceptions.md`
- One exception class per domain concept, named after the event (`UserNotFoundException`)
- Extend `RuntimeException` — no checked exceptions in service layer
- Place in the same package as the domain class they relate to
- Always register in `GlobalExceptionHandler`

### Custom Validations — `references/custom-validations.md`
- One `@interface` annotation + one `ConstraintValidator` implementation per rule
- Keep validators stateless; inject Spring beans via constructor if needed
- Let `@NotBlank` / `@NotNull` handle nulls — custom validators assume non-null input

### Error Handling — `references/error-handling.md`
- `@RestControllerAdvice` for all global exception handling
- Never leak stack traces — always return `ErrorResponse` record
- Map every domain exception to a specific HTTP status

### Configuration & Profiles — `references/configuration.md`
- YAML only — never `application.properties`
- Shared config in `application.yml`; overrides in `application-{profile}.yml`
- Bind custom properties with `@ConfigurationProperties` on a `record`
- Never hardcode `spring.profiles.active` in `application.yml`

### JPA, Datasource & HikariCP — `references/jpa-datasource.md`
- `open-in-view: false` always — never leave it at Spring Boot's default (`true`)
- `ddl-auto: validate` as default; `none` when Liquibase/Flyway manages the schema; never `update`
- Pool size driven by DB capacity, not thread count — 10–20 standard, up to 50 with virtual threads
- Set `connection-timeout`, `max-lifetime`, and `keepalive-time` explicitly in prod
- Enable `generate_statistics` and SQL logging only in dev to detect N+1

---

## Java 21 Features

| Feature | Use for |
|---|---|
| `record` | DTOs, value objects, config properties |
| `sealed interface` + `permits` | Discriminated union types (event types, result types) |
| Pattern matching `instanceof` | Type checks in service logic |
| Text blocks `"""..."""` | SQL strings, JSON templates in tests |
| `var` | Local variable inference when type is obvious from RHS |

---

## Advanced Topics

### MapStruct — `references/mapstruct.md`
- Use MapStruct for all entity ↔ DTO mappings when the project has 3+ mappers
- `componentModel = "spring"` always — enables injection via `@RequiredArgsConstructor`
- Declare Lombok processor before MapStruct in `annotationProcessorPaths`
- Use `@MappingTarget` for update operations — no need to call `save()` after mapping

### Transactions — `references/transactions.md`
- `@Transactional` only on `public` methods on the **implementation** class, never the interface
- `readOnly = true` on all reads — mandatory, not optional
- Use `REQUIRES_NEW` for audit logs and notifications that must persist independently
- Never do external I/O (HTTP, email) inside a transaction — publish an event instead
- Beware self-invocation: calling a `@Transactional` method from within the same class bypasses the proxy

### Virtual Threads — `references/virtual-threads.md`
- Enable with `spring.threads.virtual.enabled: true` (Spring Boot 3.2+) — no code changes needed
- Ideal for I/O-bound workloads (DB, HTTP calls); no benefit for CPU-bound work
- Avoid `synchronized` blocks with I/O inside — causes carrier thread pinning; use `ReentrantLock`
- Size HikariCP pool for DB capacity, not thread count — increase `maximum-pool-size` accordingly
- Use `StructuredTaskScope` for parallel fan-out with automatic cancellation

## Hard Rules

- `javax.*` → always `jakarta.*`
- No `@Autowired` on fields — always `@RequiredArgsConstructor`
- No manual getters/setters/constructors when Lombok covers it
- No raw `Optional.get()` — always `.orElseThrow()` or `.orElse()`
- No `System.out.println` — use `@Slf4j` + `log.debug/info/warn/error`
- Never expose entities outside the service layer
