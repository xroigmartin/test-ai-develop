# Prompts — Todo API

## Iteración base (ejecutar en orden en cada rama)

### Prompt 1 — Entidad y repositorio
Implementa la entidad Todo con los campos: id, title, description,
completed, createdAt, updatedAt. Usa JPA, Lombok y PostgreSQL.
Crea también el repositorio JPA.

### Prompt 2 — CRUD completo
Crea el servicio y el controller REST para un CRUD completo de Todo.
Endpoints: GET /todos, GET /todos/{id}, POST /todos,
PUT /todos/{id}, PATCH /todos/{id}/complete, DELETE /todos/{id}

### Prompt 3 — Validaciones
Añade validaciones con Bean Validation: title obligatorio
y máximo 100 caracteres, description máximo 500 caracteres.
Maneja los errores de validación con un GlobalExceptionHandler.

### Prompt 4 — Migración de BD
Crea el schema SQL para la tabla todos con todos los campos,
constraints y los índices necesarios.

## Prompts de validación (para verificar que Claude respeta el CLAUDE.md)

### Validación — Gestión de errores
Implementa el caso de uso de obtener un Todo por ID, incluyendo
el manejo del caso en que no existe.

### Validación — TDD
Implementa el caso de uso de marcar un Todo como completado.
Empieza por los tests.

### Validación — Arquitectura hexagonal
Implementa el caso de uso de listar todos los Todos con paginación
y filtrado por estado (completado/pendiente).