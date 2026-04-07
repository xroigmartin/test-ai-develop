package xroigmartin.test_ia_develop.domain.model;

import xroigmartin.test_ia_develop.domain.exception.TodoAlreadyCompletedException;

import java.time.LocalDateTime;
import java.util.Objects;

public class Todo {

    private Long id;
    private String title;
    private String description;
    private boolean completed;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Todo(String title, String description) {
        validateTitle(title);
        this.title = title;
        this.description = description;
        this.completed = false;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public Todo(Long id, String title, String description, boolean completed,
                LocalDateTime createdAt, LocalDateTime updatedAt) {
        validateTitle(title);
        this.id = id;
        this.title = title;
        this.description = description;
        this.completed = completed;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public void complete() {
        if (this.completed) {
            throw new TodoAlreadyCompletedException(this.id);
        }
        this.completed = true;
        this.updatedAt = LocalDateTime.now();
    }

    public void update(String title, String description) {
        validateTitle(title);
        this.title = title;
        this.description = description;
        this.updatedAt = LocalDateTime.now();
    }

    private void validateTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title must not be null or blank");
        }
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public boolean isCompleted() { return completed; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setId(Long id) { this.id = id; }
}
