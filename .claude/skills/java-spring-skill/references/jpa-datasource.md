# JPA, Datasource & HikariCP

## Datasource Configuration by Profile

```yaml
# application.yml — shared base, no credentials here
spring:
  datasource:
    hikari:
      auto-commit: false        # let Spring @Transactional control commits
  jpa:
    open-in-view: false         # always disable — prevents lazy loading anti-pattern in controllers
    hibernate:
      ddl-auto: validate        # safe default for all environments
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
        format_sql: false
        default_batch_fetch_size: 100  # mitigates N+1 on collections

# application-dev.yml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/mydb_dev
    username: dev
    password: dev
    hikari:
      maximum-pool-size: 10
      minimum-idle: 2
  jpa:
    show-sql: true
    properties:
      hibernate:
        format_sql: true

# application-prod.yml
spring:
  datasource:
    url: ${DB_URL}
    username: ${DB_USER}
    password: ${DB_PASSWORD}
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      connection-timeout: 3000      # ms — fail fast rather than queue indefinitely
      idle-timeout: 600000          # ms — 10 min
      max-lifetime: 1800000         # ms — 30 min, must be less than DB wait_timeout
      keepalive-time: 60000         # ms — prevent firewall from closing idle connections
      pool-name: HikariPool-Main
  jpa:
    show-sql: false
```

---

## ddl-auto by Environment

| Value | Behaviour | Use in |
|---|---|---|
| `validate` | Validates schema against entities — fails fast on mismatch | **prod, staging, dev** |
| `update` | Alters existing schema to match entities | ❌ Never — data loss risk |
| `create-drop` | Creates schema on start, drops on stop | Tests only (managed by test config) |
| `none` | Does nothing | When Liquibase / Flyway manages the schema |

Always use `validate` as the default. Use `none` when a migration tool is present.

---

## HikariCP Pool Sizing

The formula for pool size is driven by the DB, not the application:

```
pool_size = (number_of_cores * 2) + effective_spindle_count
```

For most PostgreSQL setups, **10–20 connections per app instance** is the right range.
More connections ≠ more throughput — it increases DB-side context switching.

```yaml
# With virtual threads enabled — pool becomes the real bottleneck
# Increase gradually and measure; don't set it to match thread count
spring:
  datasource:
    hikari:
      maximum-pool-size: 50     # reasonable ceiling for high-concurrency with virtual threads
      minimum-idle: 10
      connection-timeout: 3000  # fail fast — don't let requests queue for minutes
```

Key properties:

| Property | Description | Recommended |
|---|---|---|
| `maximum-pool-size` | Max concurrent connections | 10–20 (standard), up to 50 (virtual threads) |
| `minimum-idle` | Connections kept alive when idle | `maximum-pool-size / 2` |
| `connection-timeout` | Max wait to acquire a connection (ms) | `3000` |
| `idle-timeout` | How long idle connections are kept (ms) | `600000` (10 min) |
| `max-lifetime` | Max connection lifetime (ms) | `1800000` (30 min) — must be < DB `wait_timeout` |
| `keepalive-time` | Ping interval to prevent firewall drops (ms) | `60000` (1 min) |

---

## JPA / Hibernate Properties

```yaml
spring:
  jpa:
    properties:
      hibernate:
        # Dialect — set explicitly, don't rely on auto-detection
        dialect: org.hibernate.dialect.PostgreSQLDialect

        # Batch inserts and updates — reduces round trips on bulk operations
        jdbc.batch_size: 25
        order_inserts: true
        order_updates: true

        # N+1 mitigation for collections — fetches in batches instead of one-by-one
        default_batch_fetch_size: 100

        # Second-level cache (only if using Ehcache / Caffeine / Redis)
        cache:
          use_second_level_cache: false
          use_query_cache: false

        # Statistics — enable only in dev to detect N+1 and slow queries
        generate_statistics: false
```

---

## Detecting N+1 Queries

Enable only in `application-dev.yml`:

```yaml
spring:
  jpa:
    properties:
      hibernate:
        generate_statistics: true
logging:
  level:
    org.hibernate.stat: DEBUG
    org.hibernate.SQL: DEBUG
    org.hibernate.orm.jdbc.bind: TRACE  # logs bind parameters
```

Signs of N+1 in logs:
- Same `SELECT` repeated N times with different `id` values
- `StatisticsImpl` showing `prepareStatement` count >> expected query count

Fix options (in order of preference):
1. `JOIN FETCH` in `@Query` for known access patterns
2. `@EntityGraph` for dynamic fetch strategies
3. `default_batch_fetch_size` for collection associations

---

## Multiple Datasources

```java
// Primary datasource — default for all repositories
@Configuration
@EnableJpaRepositories(
    basePackages = "com.example.user",
    entityManagerFactoryRef = "primaryEntityManagerFactory",
    transactionManagerRef = "primaryTransactionManager"
)
public class PrimaryDataSourceConfig {

    @Primary
    @Bean
    @ConfigurationProperties("spring.datasource.primary")
    public DataSource primaryDataSource() {
        return DataSourceBuilder.create().build();
    }

    @Primary
    @Bean
    public LocalContainerEntityManagerFactoryBean primaryEntityManagerFactory(
            @Qualifier("primaryDataSource") DataSource dataSource,
            JpaVendorAdapter jpaVendorAdapter) {
        LocalContainerEntityManagerFactoryBean factory = new LocalContainerEntityManagerFactoryBean();
        factory.setDataSource(dataSource);
        factory.setPackagesToScan("com.example.user");
        factory.setJpaVendorAdapter(jpaVendorAdapter);
        return factory;
    }

    @Primary
    @Bean
    public PlatformTransactionManager primaryTransactionManager(
            @Qualifier("primaryEntityManagerFactory") EntityManagerFactory emf) {
        return new JpaTransactionManager(emf);
    }
}

// Secondary datasource — mirrors the pattern above with its own packages and beans
// ⚠️ Multiple datasources disable Spring Boot's auto-configuration — all beans must be declared manually
@Configuration
@EnableJpaRepositories(
    basePackages = "com.example.reporting",
    entityManagerFactoryRef = "reportingEntityManagerFactory",
    transactionManagerRef = "reportingTransactionManager"
)
public class ReportingDataSourceConfig {

    @Bean
    @ConfigurationProperties("spring.datasource.reporting")
    public DataSource reportingDataSource() {
        return DataSourceBuilder.create().build();
    }

    @Bean
    public LocalContainerEntityManagerFactoryBean reportingEntityManagerFactory(
            @Qualifier("reportingDataSource") DataSource dataSource,
            JpaVendorAdapter jpaVendorAdapter) {
        LocalContainerEntityManagerFactoryBean factory = new LocalContainerEntityManagerFactoryBean();
        factory.setDataSource(dataSource);
        factory.setPackagesToScan("com.example.reporting");
        factory.setJpaVendorAdapter(jpaVendorAdapter);
        return factory;
    }

    @Bean
    public PlatformTransactionManager reportingTransactionManager(
            @Qualifier("reportingEntityManagerFactory") EntityManagerFactory emf) {
        return new JpaTransactionManager(emf);
    }
}
```

```yaml
spring:
  datasource:
    primary:
      url: ${PRIMARY_DB_URL}
      username: ${PRIMARY_DB_USER}
      password: ${PRIMARY_DB_PASSWORD}
    reporting:
      url: ${REPORTING_DB_URL}
      username: ${REPORTING_DB_USER}
      password: ${REPORTING_DB_PASSWORD}
```

---

## ❌ Anti-patterns

```yaml
# ❌ ddl-auto: update in any persistent environment — silently drops columns on rename
spring:
  jpa:
    hibernate:
      ddl-auto: update

# ❌ open-in-view: true (Spring Boot default) — keeps DB connection open through view rendering
# Always set explicitly to false
spring:
  jpa:
    open-in-view: true

# ❌ No connection-timeout — requests queue indefinitely on pool exhaustion
spring:
  datasource:
    hikari:
      maximum-pool-size: 10
      # missing connection-timeout — threads pile up silently under load

# ❌ max-lifetime greater than DB wait_timeout — connections get closed by DB mid-use
spring:
  datasource:
    hikari:
      max-lifetime: 86400000  # 24h — most DBs close idle connections much sooner
```

```java
// ❌ show-sql: true in prod — logs every query, kills performance under load
// ❌ Hardcoding datasource URL — always use ${ENV_VAR} in prod config
// ❌ Relying on auto-detected dialect — set it explicitly to avoid surprises on version upgrades
```
