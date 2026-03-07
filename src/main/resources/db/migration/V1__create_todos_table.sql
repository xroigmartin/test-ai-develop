-- Tabla principal de tareas
CREATE TABLE todos (
    id          UUID         NOT NULL,
    title       VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    completed   BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMP    NOT NULL,
    updated_at  TIMESTAMP    NOT NULL,

    CONSTRAINT pk_todos PRIMARY KEY (id)
);

-- Índice para filtrar por estado (completado/pendiente)
CREATE INDEX idx_todos_completed ON todos (completed);

-- Índice para ordenar por fecha de creación (descendente)
CREATE INDEX idx_todos_created_at ON todos (created_at DESC);
