CREATE TABLE IF NOT EXISTS todos (
    id          BIGSERIAL       PRIMARY KEY,
    title       VARCHAR(100)    NOT NULL,
    description VARCHAR(500),
    completed   BOOLEAN         NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP       NOT NULL DEFAULT NOW()
);

-- Búsquedas por estado (listados filtrados por completado/pendiente)
CREATE INDEX IF NOT EXISTS idx_todos_completed ON todos (completed);

-- Orden cronológico inverso (listado principal)
CREATE INDEX IF NOT EXISTS idx_todos_created_at ON todos (created_at DESC);
