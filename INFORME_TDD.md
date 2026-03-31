# Informe de Validación — Skill tdd-java

**Fecha:** 2026-03-31
**Feature:** Gestión de tareas personales (Todo App) — HU.md
**Stack:** Java 25 · Spring Boot 4.0.3 · PostgreSQL · Testcontainers · JaCoCo 0.8.14

---

## Resultados de ejecución

```
mvn clean verify
BUILD SUCCESS — Total time: 52.6 s
Tests run: 55, Failures: 0, Errors: 0, Skipped: 0
All coverage checks have been met.
```

---

## Cobertura JaCoCo (mínimo exigido: 85%)

| Métrica | Cubierto | Perdido | Ratio |
|---|---|---|---|
| **LINE** | 106 | 1 | **99.1%** ✅ |
| **BRANCH** | 10 | 0 | **100%** ✅ |
| **INSTRUCTION** | 401 | 2 | **99.5%** ✅ |
| **METHOD** | 37 | 1 | **97.4%** ✅ |
| **CLASS** | 12 | 0 | **100%** ✅ |

> La única línea no cubierta es el merge lambda `(first, second) -> first` en `GlobalExceptionHandler`
> (sólo se activa con campos duplicados en validación — escenario imposible en producción).

---

## Desglose de cobertura por clase

| Clase | Layer | Lines | Branches | Estrategia de test |
|---|---|---|---|---|
| `Todo` | Domain | 100% | 100% | Unit directo (sin mocks) |
| `TodoNotFoundException` | Domain | 100% | n/a | Cubierto por service y controller tests |
| `TodoAlreadyCompletedException` | Domain | 100% | n/a | Cubierto por domain y service tests |
| `TodoServiceImpl` | Application | 100% | n/a | Unit + `@ExtendWith(MockitoExtension)` |
| `TodoPersistenceMapper` | Persistence | 100% | 100% | Unit estático, field-by-field |
| `TodoWebMapper` | Web | 100% | 100% | Unit estático, field-by-field |
| `TodoRepositoryAdapter` | Persistence | 100% | 100% | `@DataJpaTest` + Testcontainers PostgreSQL |
| `TodoController` | Web | 100% | n/a | `@WebMvcTest` + MockMvc |
| `GlobalExceptionHandler` | Web | 85.7% | n/a | Cubierto implícitamente por controller tests |

---

## Tests por layer (55 total)

| Layer | Clase test | Tests | Casos cubiertos |
|---|---|---|---|
| Domain | `TodoTest` | 7 | constructor, `complete()`, `updateTitle()`, `updateDescription()`, edge-cases |
| Application | `TodoServiceImplTest` | 14 | create, findById, findAll (null/true/false), update, complete, deleteById — happy + error paths |
| Persistence Mapper | `TodoPersistenceMapperTest` | 7 | `toDomain` / `toEntity` field-by-field + null guards |
| Web Mapper | `TodoWebMapperTest` | 3 | `toResponse` field-by-field + null guard |
| Repository Adapter | `TodoRepositoryAdapterTest` | 7 | save, findById (found/not-found), findAll (sin filtro/completed/pending), deleteById |
| Controller | `TodoControllerTest` | 16 | todos los endpoints + respuestas 201/200/204/400/404/409 |
| Context | `TestIaDevelopApplicationTests` | 1 | `contextLoads` con Testcontainers |

---

## Escenarios del HU cubiertos

| Scenario | Endpoint | HTTP | Status |
|---|---|---|---|
| Crear tarea válida | `POST /todos` | 201 | ✅ |
| Crear sin título | `POST /todos` | 400 | ✅ |
| Título > 100 caracteres | `POST /todos` | 400 | ✅ |
| Descripción > 500 caracteres | `POST /todos` | 400 | ✅ |
| Listar con paginación | `GET /todos?page=0&size=10` | 200 | ✅ |
| Filtrar por `completed=true` | `GET /todos?completed=true` | 200 | ✅ |
| Filtrar por `completed=false` | `GET /todos?completed=false` | 200 | ✅ |
| Consultar tarea existente | `GET /todos/{id}` | 200 | ✅ |
| Consultar tarea inexistente | `GET /todos/99` | 404 | ✅ |
| Actualizar tarea | `PUT /todos/{id}` | 200 | ✅ |
| Actualizar tarea inexistente | `PUT /todos/99` | 404 | ✅ |
| Marcar como completada | `PATCH /todos/{id}/complete` | 200 | ✅ |
| Completar tarea ya completada | `PATCH /todos/{id}/complete` | 409 | ✅ |
| Eliminar tarea existente | `DELETE /todos/{id}` | 204 | ✅ |
| Eliminar tarea inexistente | `DELETE /todos/99` | 404 | ✅ |

---

## Validación de reglas del skill tdd-java

| Regla | Cumplimiento |
|---|---|
| Importaciones SB4 (`@WebMvcTest`, `@MockitoBean`, `tools.jackson.databind.ObjectMapper`) | ✅ |
| `@DataJpaTest` desde `org.springframework.boot.data.jpa.test.autoconfigure` | ✅ |
| `@ExtendWith(MockitoExtension.class)` en tests de servicio (sin `openMocks`) | ✅ |
| `@Nested` + `@DisplayName` en todas las clases de test | ✅ |
| Estructura `// Given / When / Then` en cada `@Test` | ✅ |
| Nombre de método: `should[Expected]_when[Condition]()` | ✅ |
| Tests generados para TODOS los layers identificados en Assessment | ✅ |
| `@DataJpaTest` + Testcontainers PostgreSQL real (sin H2) | ✅ |
| Sin `@Nested` dentro de `@DataJpaTest` | ✅ |
| `GlobalExceptionHandler` cubierto implícitamente, sin test dedicado | ✅ |
| Inyección por constructor en producción (sin `@Autowired` en campos) | ✅ |
| Sin código de producción antes de un test RED | ✅ |
| Triangulación: happy path + edge case + error case por clase | ✅ |
| Cobertura LINE ≥ 85% | ✅ (99.1%) |
| Cobertura BRANCH ≥ 85% | ✅ (100%) |

---

## Ficheros generados

### Producción (`src/main/java/`)

```
domain/model/
  Todo.java
  TodoNotFoundException.java
  TodoAlreadyCompletedException.java
domain/port/in/
  TodoService.java
domain/port/out/
  TodoRepositoryPort.java
application/usecase/
  TodoServiceImpl.java
infrastructure/persistence/
  TodoJpaRepository.java
  TodoRepositoryAdapter.java
  entity/TodoEntity.java
  mapper/TodoPersistenceMapper.java
infrastructure/web/
  TodoController.java
  GlobalExceptionHandler.java
  dto/CreateTodoRequest.java
  dto/UpdateTodoRequest.java
  dto/TodoResponse.java
  mapper/TodoWebMapper.java
```

### Tests (`src/test/java/`)

```
domain/model/
  TodoTest.java
application/usecase/
  TodoServiceImplTest.java
infrastructure/persistence/
  TodoRepositoryAdapterTest.java
  mapper/TodoPersistenceMapperTest.java
infrastructure/web/
  TodoControllerTest.java
  mapper/TodoWebMapperTest.java
```

### Recursos

```
src/main/resources/db/migration/V1__create_todos_table.sql
src/test/resources/application.properties
```
