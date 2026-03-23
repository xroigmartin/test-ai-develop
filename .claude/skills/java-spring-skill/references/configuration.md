# Configuration & Profiles

## File Structure

```
src/main/resources/
├── application.yml           # shared — app name, JPA, custom properties base
├── application-dev.yml       # local DB, show-sql, DEBUG logging
├── application-prod.yml      # env vars, no show-sql, INFO logging
└── application-test.yml      # H2 or Testcontainers, isolated test config
```

Activate profile via environment variable — never in `application.yml`:
```bash
SPRING_PROFILES_ACTIVE=dev
```

---

## application.yml (shared base)

```yaml
spring:
  application:
    name: my-service
  jpa:
    hibernate:
      ddl-auto: validate        # never 'create-drop' in shared config
    open-in-view: false         # always disable — prevents lazy loading issues in controllers

app:
  mail:
    host: localhost
    port: 25
    timeout: 5s
  pagination:
    default-page-size: 20
    max-page-size: 100
```

---

## application-dev.yml

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/mydb_dev
    username: dev
    password: dev
  jpa:
    show-sql: true
    properties:
      hibernate:
        format_sql: true

logging:
  level:
    com.example: DEBUG
    org.springframework.web: DEBUG
```

---

## application-prod.yml

```yaml
spring:
  datasource:
    url: ${DB_URL}
    username: ${DB_USER}
    password: ${DB_PASSWORD}
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
  jpa:
    show-sql: false

logging:
  level:
    com.example: INFO
    root: WARN
```

---

## Binding Custom Properties with @ConfigurationProperties

Always use a `record` for immutable config groups:

```java
@ConfigurationProperties(prefix = "app.mail")
public record MailProperties(
    String host,
    int port,
    String username,
    String password,
    Duration timeout
) {}

@ConfigurationProperties(prefix = "app.pagination")
public record PaginationProperties(int defaultPageSize, int maxPageSize) {}
```

Register in a `@Configuration` or on `@SpringBootApplication`:
```java
@EnableConfigurationProperties({MailProperties.class, PaginationProperties.class})
@SpringBootApplication
public class Application { ... }
```

Inject and use:
```java
@Service
@RequiredArgsConstructor
public class MailServiceImpl implements MailService {
    private final MailProperties mailProperties;
    ...
}
```

---

## Conditional Beans per Profile

```java
// Load a fake implementation in dev, real one in prod
@Configuration
@Profile("dev")
public class DevMailConfig {
    @Bean
    public MailSender mailSender() {
        return new FakeMailSender(); // logs instead of sending
    }
}

@Configuration
@Profile("prod")
public class ProdMailConfig {
    @Bean
    public MailSender mailSender(MailProperties props) {
        return new SmtpMailSender(props);
    }
}
```

---

## ❌ Anti-patterns

```yaml
# ❌ Never hardcode active profile
spring:
  profiles:
    active: dev  # breaks prod deployments silently

# ❌ Never put secrets in committed yml files
spring:
  datasource:
    password: supersecret123  # use ${DB_PASSWORD} env var instead

# ❌ Never use application.properties — use YAML for hierarchy and readability
server.port=8080
spring.datasource.url=jdbc:postgresql://...
```

```java
// ❌ Never read properties with @Value for grouped config — use @ConfigurationProperties
@Value("${app.mail.host}")
private String mailHost;
@Value("${app.mail.port}")
private int mailPort;
// Use MailProperties record instead
```
