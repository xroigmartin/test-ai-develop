# Changelog

Todos los cambios notables de este proyecto se documentan aquí.

El formato sigue [Keep a Changelog](https://keepachangelog.com/es/1.0.0/).

## [Unreleased]

### Added
- Modelo de dominio `Todo` con los campos id, título, descripción, estado completado y marcas de tiempo
- Value Objects `TodoId` y `TodoTitle` con validación integrada (título obligatorio, máximo 100 caracteres)
- Dominio evento `TodoCreated` para notificar la creación de tareas
- Puerto de repositorio `TodoRepositoryPort` como contrato entre dominio e infraestructura
- Entidad JPA `TodoJpaEntity` para la persistencia en PostgreSQL
- Repositorio Spring Data JPA `TodoJpaRepository` con soporte para filtrar por estado
- Adaptador de persistencia `TodoPersistenceAdapter` que implementa el puerto de dominio
- Jerarquía de excepciones de dominio: `TodoNotFoundException`, `TodoAlreadyCompletedException`, `InvalidTodoTitleException`
- Cobertura de tests unitarios superior al 85% en todas las clases
- API REST completa con endpoints GET /todos, GET /todos/{id}, POST /todos, PUT /todos/{id}, PATCH /todos/{id}/complete, DELETE /todos/{id}
- Manejador global de errores (`GlobalExceptionHandler`) con respuestas RFC 9457 ProblemDetail
- Validaciones de entrada con Bean Validation: título obligatorio y máximo 100 caracteres, descripción máximo 500 caracteres
- Respuestas de error estructuradas con código de error `VALIDATION_ERROR` y detalle de campos inválidos
- Migración de base de datos gestionada con Flyway: schema SQL de la tabla `todos` con constraints y índices
- Índices sobre los campos `completed` y `created_at` para optimizar las consultas de filtrado y ordenación
- Tests de integración que verifican la estructura de la tabla, nulabilidad de columnas e índices creados
- Manejo explícito del caso "Todo no encontrado" en la consulta por ID, devolviendo 404 con detalle del recurso
