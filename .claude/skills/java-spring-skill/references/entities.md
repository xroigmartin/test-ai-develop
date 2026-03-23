# Entities

## Base Entity Pattern

```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "users")
@EntityListeners(AuditingEntityListener.class)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @Column(nullable = false)
    private boolean active = true;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;
}
```

Enable auditing in your main class or a `@Configuration`:
```java
@EnableJpaAuditing
@SpringBootApplication
public class Application { ... }
```

---

## Shared Base Entity (for reuse across entities)

```java
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
public abstract class BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;
}

// Usage
@Entity
@Table(name = "orders")
@Data
@EqualsAndHashCode(callSuper = true)
public class Order extends BaseEntity {
    private String status;
    ...
}
```

---

## Relationships

```java
// One-to-Many — owner side on the Many
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "orders")
public class Order extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @ToString.Exclude  // prevent accidental lazy loading in toString/logs
    private User user;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude
    private List<OrderLine> lines = new ArrayList<>();
}

// Many-to-Many — use a join entity instead of @ManyToMany when the join table has extra columns
@Entity
@Table(name = "user_roles")
public class UserRole extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    private Role role;

    private LocalDateTime assignedAt;
}
```

---

## Enums

```java
// Always store as STRING — never ORDINAL (breaks on reorder)
@Enumerated(EnumType.STRING)
@Column(nullable = false, length = 20)
private Status status;

public enum Status { PENDING, ACTIVE, CANCELLED }
```

---

## @ToString.Exclude on Lazy Relations

Lombok's `@Data` generates `toString()` that accesses all fields — including lazy collections.
This triggers unintended DB queries when logging or debugging.

```java
// ✅ Always exclude lazy relations from toString
@ManyToOne(fetch = FetchType.LAZY)
@ToString.Exclude
private User user;

@OneToMany(mappedBy = "order")
@ToString.Exclude
private List<OrderLine> lines;
```

---

## ❌ Anti-patterns

```java
// ❌ ORDINAL enum storage — breaks if enum order changes
@Enumerated(EnumType.ORDINAL)
private Status status;

// ❌ Eager fetching on collections — causes N+1 and performance issues
@OneToMany(fetch = FetchType.EAGER)
private List<Order> orders;

// ❌ Missing @NoArgsConstructor — JPA cannot instantiate the entity
@Data
@Builder
@Entity
public class User { ... } // JPA will throw at startup

// ❌ Bidirectional without mappedBy — creates duplicate join table
@OneToMany
private List<Order> orders; // missing mappedBy — creates a separate join table

// ❌ CascadeType.ALL on @ManyToOne — propagates delete to parent
@ManyToOne(cascade = CascadeType.ALL)
private User user; // deleting an order would delete the user
```
