package xroigmartin.test_ia_develop.domain.model;

import xroigmartin.test_ia_develop.domain.exception.TodoAlreadyCompletedException;

import java.time.LocalDateTime;
import java.util.Optional;

public class Todo {

    private final TodoId id;
    private TodoTitle title;
    private String description;
    private boolean completed;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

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

    public void complete() {
        if (this.completed) {
            throw new TodoAlreadyCompletedException(id.toString());
        }
        this.completed = true;
        this.updatedAt = LocalDateTime.now();
    }

    public void update(TodoTitle newTitle, String newDescription) {
        this.title = newTitle;
        this.description = newDescription;
        this.updatedAt = LocalDateTime.now();
    }

    public TodoId getId() {
        return id;
    }

    public TodoTitle getTitle() {
        return title;
    }

    public Optional<String> getDescription() {
        return Optional.ofNullable(description);
    }

    public boolean isCompleted() {
        return completed;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
