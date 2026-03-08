# Todo API — Contexto del Proyecto

## Stack
- Java 25 + Spring Boot 4
- PostgreSQL
- Maven

## Características modernas de Java 25 — OBLIGATORIO
- Usar **Records** para todos los DTOs y objetos de valor
- Usar **sealed classes** para jerarquías de tipos cerradas
- Usar **pattern matching** (instanceof, switch expressions)
- Usar **Optional** correctamente, nunca retornar null
- Preferir **var** para variables locales cuando mejora legibilidad

## Arquitectura Hexagonal (Ports & Adapters)

### Tácticas DDD obligatorias
- **Entities**: objetos con identidad propia (Todo con TodoId como Value Object)
- **Value Objects**: inmutables, sin identidad, comparados por valor — usar Records
- **Aggregates**: Todo es el aggregate root, define los límites de consistencia
- **Domain Events**: publicar eventos cuando cambia estado (TodoCreated, TodoCompleted)
- **Repository**: interfaz en el dominio, implementación en infraestructura
- **Domain Services**: lógica que no pertenece a una entidad concreta

## Dominio

### Lombok en clases de dominio
- Usar Lombok en todas las clases de dominio que no sean Records
- Aggregate roots y Entities: @Getter, @Builder, @EqualsAndHashCode(of = "id")
- NUNCA generar getters, setters o constructores a mano
- Los Value Objects son Records — no necesitan Lombok
- Los Domain Events son Records — no necesitan Lombok

## Mappers

### Estrategia — métodos estáticos con @UtilityClass
- Los mappers NO son @Component ni beans de Spring
- Usar @UtilityClass de Lombok — genera constructor privado y métodos estáticos
- Se invocan directamente: TodoWebMapper.toResponse(todo)
- Un mapper por adaptador:
  - infrastructure/persistence/mapper/TodoPersistenceMapper
  - infrastructure/web/mapper/TodoWebMapper
- Nunca mapear en el controller ni en el repository directamente

### Ejemplo obligatorio
```java
@UtilityClass
public class TodoWebMapper {
    public TodoResponse toResponse(Todo todo) { ... }
    public Todo toDomain(CreateTodoRequest request) { ... }
}
```

### Estructura de paquetes actualizada
```
com.tuempresa.todoapi/
├── domain/
│   ├── model/
│   │   ├── Todo.java              # Aggregate root
│   │   ├── TodoId.java            # Value Object (Record)
│   │   ├── TodoTitle.java         # Value Object (Record)
│   │   └── event/
│   │       ├── TodoCreated.java   # Domain Event (Record)
│   │       └── TodoCompleted.java # Domain Event (Record)
│   ├── port/
│   │   ├── in/                    # Use case interfaces
│   │   └── out/                   # Repository/external interfaces
│   └── service/                   # Domain services
├── application/
│   └── usecase/                   # Orquestación, manejo de domain events
├── infrastructure/
│   ├── persistence/
│   └── web/
└── config/
```

### Reglas de dependencia — NUNCA violar
- El dominio NO depende de Spring, JPA, ni ningún framework
- Los ports son interfaces definidas en el dominio
- La infraestructura depende del dominio, nunca al revés
- Los DTOs son Records en el paquete web/dto
- Las entidades JPA son clases separadas en persistence/entity

### Ejemplo de estructura para un caso de uso
```java
// domain/port/in/CreateTodoUseCase.java
public interface CreateTodoUseCase {
    Todo execute(CreateTodoCommand command);
}

// domain/port/out/TodoRepositoryPort.java  
public interface TodoRepositoryPort {
    Todo save(Todo todo);
    Optional<Todo> findById(TodoId id);
}

// infrastructure/web/dto/CreateTodoRequest.java
public record CreateTodoRequest(
    @NotBlank @Size(max = 100) String title,
    @Size(max = 500) String description
) {}
```

## Testing — REGLAS NO NEGOCIABLES

### Regla estricta — orden de implementación
**NUNCA escribir código de producción sin un test en rojo primero.**

El orden es siempre:
1. Escribir test (falla en rojo)
2. Escribir mínimo código para que pase (verde)
3. Refactorizar (refactor)
4. Repetir

Si en algún momento generas código de producción sin su test, PARA y escribe el test primero.

### Tests unitarios — TDD (JUnit 5 + Mockito)
- Cada caso de uso tiene su test ANTES de la implementación
- Mockear todos los ports de salida
- Nomenclatura: `should_[resultado]_when_[condicion]`
- Un test por comportamiento, no por método

### Tests de aceptación — BDD (Cucumber + JUnit 5)
- Cada endpoint tiene su fichero `.feature` en `src/test/resources/features/`
- Escenarios en Gherkin en español
- Steps en `src/test/java/.../bdd/steps/`
- Estructura del escenario:
```gherkin
# features/todo-management.feature
Feature: Gestión de tareas

  Scenario: Crear una nueva tarea exitosamente
    Given el sistema está disponible
    When creo una tarea con título "Aprender hexagonal" y descripción "Practicar arquitectura"
    Then la tarea se crea con estado pendiente
    And recibo un código de respuesta 201
```

### Tests de integración (Testcontainers)
- Un test por endpoint usando PostgreSQL real
- `@SpringBootTest` + `@AutoConfigureMockMvc`
- Verifican el flujo completo request → BD → response

### Testcontainers — OBLIGATORIO, sin excepciones
- NUNCA usar H2 ni ninguna base de datos embebida para tests
- TODOS los tests que tocan persistencia usan Testcontainers con PostgreSQL real
- Si no hay Testcontainers disponible, el test no se escribe hasta configurarlo
- Configuración base obligatoria en todos los tests de integración:
```java
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class TodoIntegrationTest {

    @Container
    static PostgreSQLContainer postgres =
        new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }
}
```

### Cobertura mínima obligatoria
- Cobertura global mínima: 85% — por debajo el build falla
- Objetivo: 95-100% en clases de dominio y casos de uso
- Cada clase individualmente: mínimo 85% de cobertura
- Las clases de excepción (dominio, aplicación, infraestructura) 
  deben tener tests que las instancien y verifiquen su mensaje y errorCode
- Configurar Jacoco en el pom.xml con estos umbrales — el build falla 
  si no se cumplen

### Configuración Jacoco obligatoria en pom.xml
```xml

    org.jacoco
    jacoco-maven-plugin
    
        
            check
            check
            
                
                    
                        BUNDLE
                        
                            
                                LINE
                                COVEREDRATIO
                                0.85
                            
                        
                    
                    
                        CLASS
                        
                            
                                LINE
                                COVEREDRATIO
                                0.85
                            
                        
                    
                
            
        
    

```

### Tests de excepciones — obligatorio
Cada clase de excepción necesita un test que verifique:
- Se puede instanciar correctamente
- El mensaje es el esperado
- El errorCode es el correcto
- La causa se propaga si aplica
```java
@Test
void should_create_exception_with_correct_message_and_error_code() {
    var exception = new TodoNotFoundException(TodoId.of("123"));
    assertThat(exception.getMessage()).contains("123");
    assertThat(exception.getErrorCode()).isEqualTo("TODO_NOT_FOUND");
}
```

### Dependencias a añadir al pom.xml
```xml


    io.cucumber
    cucumber-java
    test


    io.cucumber
    cucumber-spring
    test


    io.cucumber
    cucumber-junit-platform-engine
    test

```

## Convenciones generales
- Idioma del código: inglés (variables, métodos, clases)
- Idioma de comentarios y commits: español
- Manejo de errores: GlobalExceptionHandler con ProblemDetail (RFC 9457)
- Logging: SLF4J, nunca System.out.println
- No usar field injection (@Autowired en campos), siempre constructor injection

## Comandos del proyecto
- `mvn test` — pasar todos los tests
- `mvn verify` — tests + análisis estático
- `mvn spring-boot:run` — arrancar en local

## Workflow obligatorio — SIN EXCEPCIONES

Para cada funcionalidad nueva, en este orden exacto:
1. Escribir el escenario Gherkin (.feature)
2. Escribir el test unitario (rojo)
3. Implementar el código mínimo (verde)
4. Escribir test de integración
5. Refactorizar si es necesario
6. `mvn test` — todos en verde antes de continuar
7. Nunca pasar al siguiente prompt sin completar este ciclo

## Gestión de errores

### Jerarquía completa de excepciones
Todas las excepciones extienden BaseException con errorCode y mensaje.

**Dominio** — `domain/exception/`
Errores que el negocio entiende y nombra. No importan nada de Spring.
- TodoNotFoundException
- TodoAlreadyCompletedException  
- InvalidTodoTitleException

**Aplicación** — `application/exception/`
Errores de orquestación entre aggregates o violaciones de políticas 
que cruzan fronteras de un solo aggregate.
- BusinessPolicyViolationException → 422
- ConcurrentModificationException → 409
- UseCaseExecutionException → 500

**Infraestructura** — `infrastructure/exception/`
Errores técnicos, nunca exponer detalles al cliente.
- PersistenceException → 500
- ExternalServiceException → 500
- EventPublishingException → 500

### Reglas estrictas
- Cada capa solo lanza sus propias excepciones
- La capa de aplicación PUEDE capturar InfrastructureException 
  y relanzar como ApplicationException con contexto de negocio
- El dominio NUNCA captura nada — deja propagar o lanza la suya
- GlobalExceptionHandler es el ÚNICO punto de traducción a HTTP
- Logging con contexto completo SOLO en GlobalExceptionHandler
- Nunca exponer stacktrace ni mensaje técnico al cliente

### Mapeo HTTP
- DomainException no mapeada → 400
- TodoNotFoundException → 404
- TodoAlreadyCompletedException → 409
- BusinessPolicyViolationException → 422
- ConcurrentModificationException → 409
- UseCaseExecutionException → 500
- InfrastructureException → 500

## Mappers

### Estrategia — un mapper por adaptador
- `infrastructure/persistence/mapper/TodoPersistenceMapper` — dominio ↔ JPA entity
- `infrastructure/web/mapper/TodoWebMapper` — dominio ↔ DTOs REST

### Reglas
- Los mappers son @Component de Spring (solo en infraestructura)
- El dominio NO conoce la existencia de los mappers
- Usar MapStruct si el número de campos supera 5, manual si no
- Nunca mapear directamente en el controller ni en el repository