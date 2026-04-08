package xroigmartin.test_ia_develop.domain.model;

import java.time.LocalDateTime;

public class Todo {

    private TodoId id;
    private String title;
    private String description;
    private boolean completed;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Todo(String title, String description) {
        new TodoTitle(title);
        if (description != null) {
            new TodoDescription(description);
        }
        this.title = title;
        this.description = description;
        this.completed = false;
    }

    public static Todo create(String title, String description) {
        return new Todo(title, description);
    }

    public TodoId getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public boolean isCompleted() { return completed; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public void setId(TodoId id) { this.id = id; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public void markAsCompleted() {
        this.completed = true;
    }

    public void updateTitle(String newTitle) {
        new TodoTitle(newTitle);
        this.title = newTitle;
    }

    public void updateDescription(String newDescription) {
        if (newDescription != null) {
            new TodoDescription(newDescription);
        }
        this.description = newDescription;
    }
}
