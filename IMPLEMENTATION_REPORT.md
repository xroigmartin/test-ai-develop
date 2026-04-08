# Informe de implementación — Todo CRUD API

**Feature:** Gestión de tareas personales (HU.md)
**Fecha:** 2026-04-08
**Rama:** test-java-dev-workflow-v2
**Commits generados:** 22
**Tests:** 52 tests · 0 failures

---

## Incidencias encontradas

### INC-01 — `@WebMvcTest` movido de paquete en Spring Boot 4.x

**Gravedad:** Media  
**Fase:** Milestone 22 (RED controller test)

**Descripción:**  
El import estándar `org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest`
no existe en Spring Boot 4.0.3. La anotación se movió al módulo `spring-boot-webmvc-test`
con el nuevo paquete `org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest`.

**Síntoma:**
```
[ERROR] package org.springframework.boot.test.autoconfigure.web.servlet does not exist
```

**Resolución:**  
Se inspeccionó el contenido del jar `spring-boot-webmvc-test-4.0.3.jar` con `jar tf`
para localizar la clase correcta. Se actualizó el import del test:

```java
// ANTES (Spring Boot 3.x)
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;

// DESPUÉS (Spring Boot 4.x)
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
```

---

### INC-02 — `ObjectMapper` no disponible como bean en el slice `@WebMvcTest`

**Gravedad:** Media  
**Fase:** Milestone 23 (GREEN controller test)

**Descripción:**  
Al usar `@Autowired ObjectMapper` en el test de controller, Spring Boot 4.x no
registra automáticamente `ObjectMapper` como bean en el slice `@WebMvcTest`.
El intento de usar `@AutoConfigureJson` (`org.springframework.boot.test.autoconfigure.json`)
tampoco resolvió el problema.

**Síntoma:**
```
Unsatisfied dependency expressed through field 'objectMapper':
No qualifying bean of type 'com.fasterxml.jackson.databind.ObjectMapper' available
```

**Resolución:**  
Se eliminó la inyección de `ObjectMapper` vía `@Autowired` y se sustituyó por
una instancia local creada directamente en el campo del test:

```java
private final ObjectMapper objectMapper = new ObjectMapper();
```

Este enfoque es suficiente para serializar los DTOs de request en los tests
unitarios del controller.

---

### INC-03 — `spring-boot-test-autoconfigure` en Spring Boot 4.x sólo incluye slices JDBC y JSON

**Gravedad:** Baja (informativa)  
**Fase:** Investigación durante INC-01 e INC-02

**Descripción:**  
En Spring Boot 4.x se han fragmentado los módulos de test autoconfigure. A diferencia
de versiones anteriores donde `spring-boot-test-autoconfigure` contenía todos los slices
(web, data, json…), en 4.x cada slice vive en su módulo específico:

| Slice | Módulo Spring Boot 4.x |
|-------|------------------------|
| `@WebMvcTest` | `spring-boot-webmvc-test` |
| `@DataJpaTest` | `spring-boot-data-jpa-test` |
| `@JsonTest` | `spring-boot-test-autoconfigure` (json) |

**Impacto:**  
Los imports de tests escritos para Spring Boot 3.x necesitan actualización al migrar
a 4.x. No se encontraron más imports incorrectos en este proyecto.

---

## Decisiones técnicas

### DEC-01 — `TodoTitle` y `TodoDescription` como Value Objects con validación en constructor

**Alternativa considerada:**  
Aplicar las validaciones Bean Validation (`@NotBlank`, `@Size`) directamente en el
agregado `Todo` o únicamente en los DTOs de la capa web.

**Decisión adoptada:**  
Se implementaron `TodoTitle` y `TodoDescription` como `record` con validación en el
compact constructor. La validación ocurre en el dominio, independientemente de la
capa de entrada.

**Razón:**  
- El dominio protege sus invariantes sin depender de ningún framework.
- Las validaciones de Bean Validation en los DTOs actúan como primera barrera
  (retornan 400 antes de llegar al dominio), pero la regla de negocio vive donde
  corresponde: en el modelo de dominio.
- Si en el futuro existe una segunda entrada (batch, CLI, event) las reglas se
  respetan sin duplicar lógica.

---

### DEC-02 — `TodoApplicationService` implementa todos los in-ports en una sola clase

**Alternativa considerada:**  
Un servicio de aplicación separado por cada caso de uso
(`CreateTodoService`, `GetTodoService`, etc.).

**Decisión adoptada:**  
Una única clase `TodoApplicationService` que implementa los seis in-ports.

**Razón:**  
- Todos los casos de uso operan sobre el mismo agregado (`Todo`) y comparten el
  mismo out-port (`TodoRepository`).
- La separación en clases individuales añade complejidad estructural sin beneficio
  real para este scope (no hay distintas transacciones, distintos repositorios ni
  lógica de orquestación entre agregados).
- Si el servicio creciera con lógica compleja entre casos de uso, se puede extraer.

---

### DEC-03 — `GlobalExceptionHandler` con `ProblemDetail` (RFC 9457)

**Alternativa considerada:**  
Devolver un DTO de error personalizado o un mapa de strings.

**Decisión adoptada:**  
Se usa `ProblemDetail` de Spring Framework 6+, estándar RFC 9457 (Problem Details
for HTTP APIs).

**Razón:**  
- `ProblemDetail` está disponible en Spring Framework 7 (incluido en Spring Boot 4.x)
  sin dependencias adicionales.
- Proporciona un formato estándar e interoperable (`type`, `title`, `status`, `detail`).
- Simplifica el cliente REST ya que conoce la forma del error sin documentación adicional.

---

### DEC-04 — `@Component` / `@Service` añadidos en fase GREEN (milestone 23), no antes

**Descripción:**  
Las anotaciones `@Service` en `TodoApplicationService` y `@Component` en
`TodoWebMapper` y `TodoPersistenceMapper` se añadieron durante el milestone GREEN
del controller, no cuando se crearon las clases.

**Razón:**  
Hasta ese milestone los tests unitarios (Mockito puro, sin contexto Spring) no
requerían que las clases fueran beans. Añadir las anotaciones antes habría sido
especulativo. Al llegar al `@WebMvcTest`, Spring necesitó encontrarlos como beans
y fue el momento natural para añadir las anotaciones.

---

### DEC-05 — `TodoJpaRepository` usa `findByCompleted` derivado por Spring Data

**Alternativa considerada:**  
Usar `@Query("SELECT t FROM TodoJpaEntity t WHERE t.completed = :completed")`.

**Decisión adoptada:**  
Método derivado `findByCompleted(boolean completed, Pageable pageable)`.

**Razón:**  
- La consulta es trivial y el nombre del método es autoexplicativo.
- Spring Data genera la query automáticamente sin posibilidad de error de sintaxis JPQL.
- No requiere ninguna dependencia adicional.

---

### DEC-06 — `TodoPersistenceMapper` instanciado con `new` en tests de la capa de persistencia

**Descripción:**  
En `TodoPersistenceAdapterTest`, el mapper se instancia directamente con
`new TodoPersistenceMapper()` en lugar de usar `@Mock`.

**Razón:**  
`TodoPersistenceMapper` es una clase de utilidad sin dependencias externas. Mockearla
añadiría ruido y ocultaría bugs en el mapeo. Se prueba su comportamiento real dentro
del test del adapter, lo que cubre ambas clases de forma eficiente.

---

### DEC-07 — REFACTOR milestones omitidos (M5, M10, M25)

**Descripción:**  
Los milestones REFACTOR para el dominio (M5), el servicio de aplicación (M10) y el
controller (M25) se omitieron sin generar commit.

**Razón:**  
Tras revisar el código producido en las fases GREEN y TRIANGULATE, no se identificó
duplicación de lógica, constantes mágicas, nombres poco claros ni abstracciones
prematuras que justificaran un commit de refactoring. La regla del skill establece
que si no hay cambios reales, el milestone se salta y se anota en el resumen.

---

## Resumen de cobertura por capa

| Capa | Clases | Tests |
|------|--------|-------|
| Domain model | `Todo`, `TodoTitle`, `TodoDescription` | 10 |
| Application service | `TodoApplicationService` | 14 |
| Persistence mapper | `TodoPersistenceMapper` | 5 |
| Persistence adapter | `TodoPersistenceAdapter` | 7 |
| Web mapper | `TodoWebMapper` | 3 |
| Web controller | `TodoController` | 12 |
| Spring context | `TestIaDevelopApplicationTests` | 1 |
| **Total** | | **52** |
