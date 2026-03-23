# Repositories

## Base Structure

```java
// No @Repository annotation needed — Spring Data detects it automatically
public interface UserRepository extends JpaRepository<User, Long> {

    // Spring Data method naming — for simple conditions
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    List<User> findByActiveTrue();
    List<User> findByRoleAndActiveTrue(Role role);

    // Paginated
    Page<User> findByActive(boolean active, Pageable pageable);

    // JPQL — for complex conditions
    @Query("SELECT u FROM User u WHERE u.role = :role AND u.active = true ORDER BY u.createdAt DESC")
    List<User> findActiveByRole(@Param("role") Role role);

    // JOIN FETCH — avoid LazyInitializationException
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.orders WHERE u.id = :id")
    Optional<User> findByIdWithOrders(@Param("id") Long id);

    // Projection — fetch only needed fields (more efficient than full entity)
    @Query("SELECT new com.example.dto.UserSummary(u.id, u.name, u.email) FROM User u WHERE u.active = true")
    List<UserSummary> findAllSummaries();

    // Modifying query — requires @Modifying + @Transactional
    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.active = false WHERE u.lastLoginAt < :threshold")
    int deactivateInactiveUsers(@Param("threshold") LocalDateTime threshold);
}
```

---

## Dynamic Filters with Specifications

Use `JpaSpecificationExecutor` when filters are optional/combinable at runtime:

```java
public interface UserRepository extends JpaRepository<User, Long>,
        JpaSpecificationExecutor<User> { }

// Specification builder
public class UserSpecifications {

    public static Specification<User> hasRole(Role role) {
        return (root, query, cb) ->
            role == null ? cb.conjunction() : cb.equal(root.get("role"), role);
        // cb.conjunction() = always-true predicate — safer than null with some JPA providers
    }

    public static Specification<User> isActive(Boolean active) {
        return (root, query, cb) ->
            active == null ? cb.conjunction() : cb.equal(root.get("active"), active);
    }

    public static Specification<User> nameContains(String name) {
        return (root, query, cb) ->
            name == null ? cb.conjunction()
                         : cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%");
    }
}

// Usage in service
public Page<UserResponse> search(String name, Role role, Boolean active, Pageable pageable) {
    Specification<User> spec = Specification
        .where(UserSpecifications.nameContains(name))
        .and(UserSpecifications.hasRole(role))
        .and(UserSpecifications.isActive(active));
    return userRepository.findAll(spec, pageable).map(this::toResponse);
}
```

---

## ❌ Anti-patterns

```java
// ❌ Never add @Repository — redundant, Spring Data handles it
@Repository
public interface UserRepository extends JpaRepository<User, Long> { }

// ❌ Never use EntityManager for simple CRUD
@PersistenceContext
private EntityManager em;
public User findById(Long id) { return em.find(User.class, id); }

// ❌ Native SQL for queries that JPQL can handle — breaks portability
@Query(value = "SELECT * FROM users WHERE email = ?1", nativeQuery = true)
Optional<User> findByEmail(String email); // use JPQL instead

// ❌ @Modifying without @Transactional — will throw exception at runtime
@Modifying
@Query("UPDATE User u SET u.active = false WHERE u.id = :id")
void deactivate(@Param("id") Long id); // missing @Transactional
```
