package xroigmartin.test_ia_develop.domain.model;

import java.time.LocalDateTime;

/**
 * Aggregate root del dominio. Sin dependencias de framework.
 */
public class Todo {

    private final TodoId id;
    private final TodoTitle title;
    private final String description;
    private final boolean completed;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    private Todo(TodoId id, TodoTitle title, String description, boolean completed,
                 LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.completed = completed;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Todo create(TodoId id, TodoTitle title, String description) {
        var now = LocalDateTime.now();
        return new Todo(id, title, description, false, now, now);
    }

    public static Todo reconstitute(TodoId id, TodoTitle title, String description,
                                    boolean completed, LocalDateTime createdAt, LocalDateTime updatedAt) {
        return new Todo(id, title, description, completed, createdAt, updatedAt);
    }

    public Todo complete() {
        return new Todo(id, title, description, true, createdAt, LocalDateTime.now());
    }

    public Todo update(TodoTitle newTitle, String newDescription) {
        return new Todo(id, newTitle, newDescription, completed, createdAt, LocalDateTime.now());
    }

    public TodoId id() { return id; }
    public TodoTitle title() { return title; }
    public String description() { return description; }
    public boolean isCompleted() { return completed; }
    public LocalDateTime createdAt() { return createdAt; }
    public LocalDateTime updatedAt() { return updatedAt; }
}
