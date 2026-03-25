CREATE TABLE todos (
    id          BIGSERIAL       PRIMARY KEY,
    title       VARCHAR(100)    NOT NULL,
    description VARCHAR(500),
    completed   BOOLEAN         NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMP,
    updated_at  TIMESTAMP
);

CREATE INDEX idx_todos_completed  ON todos (completed);
CREATE INDEX idx_todos_created_at ON todos (created_at DESC);
