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

### Estructura de paquetes
```
com.tuempresa.todoapi/
├── domain/
│   ├── model/          # Entidades y objetos de valor del dominio
│   ├── port/
│   │   ├── in/         # Casos de uso (interfaces que llama el exterior)
│   │   └── out/        # Puertos de salida (interfaces hacia infraestructura)
│   └── service/        # Implementación de los casos de uso
├── application/
│   └── usecase/        # Orquestación de casos de uso complejos
├── infrastructure/
│   ├── persistence/    # Adaptadores JPA (implementan ports out)
│   │   ├── entity/     # Entidades JPA (separadas del dominio)
│   │   ├── mapper/     # Mappers entre dominio y JPA
│   │   └── repository/ # Spring Data repositories
│   └── web/            # Adaptadores REST (implementan ports in)
│       ├── controller/
│       ├── dto/        # Records para request/response
│       └── mapper/     # Mappers entre dominio y DTOs
└── config/             # Configuración Spring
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

## Testing — SIEMPRE generar tests

### Tests unitarios (JUnit 5 + Mockito)
- Cada servicio/caso de uso tiene su test unitario
- Mockear todos los ports de salida
- Nomenclatura: `should_[resultado]_when_[condicion]`
- Cobertura mínima esperada: lógica de dominio al 100%

### Tests de integración (Testcontainers)
- Un test de integración por endpoint REST
- Usar `@SpringBootTest` + `@AutoConfigureMockMvc`
- Testcontainers para levantar PostgreSQL real en tests
- Verificar request → response completo pasando por BD

### Dependencias de test a usar
```xml
<dependency>
    <groupId>org.testcontainers</groupId>
    <artifactId>postgresql</artifactId>
    <scope>test</scope>
</dependency>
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

## Workflow obligatorio
1. Antes de implementar cualquier feature: entender el caso de uso
2. Primero los tests (TDD cuando sea posible)
3. Nunca hacer commit sin que pasen los tests (`mvn test`)