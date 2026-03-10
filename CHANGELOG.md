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
