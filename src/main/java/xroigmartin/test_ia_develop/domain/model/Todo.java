package xroigmartin.test_ia_develop.domain.model;

import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import xroigmartin.test_ia_develop.domain.exception.TodoAlreadyCompletedException;

import java.time.Instant;

@Getter
@Builder
@EqualsAndHashCode(of = "id")
public class Todo {

    private final TodoId id;
    private TodoTitle title;
    private String description;
    private boolean completed;
    private final Instant createdAt;
    private Instant updatedAt;

    public static Todo create(TodoId id, TodoTitle title, String description) {
        var now = Instant.now();
        return Todo.builder()
                .id(id)
                .title(title)
                .description(description)
                .completed(false)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    public void update(TodoTitle newTitle, String newDescription) {
        this.title = newTitle;
        this.description = newDescription;
        this.updatedAt = Instant.now();
    }

    public void complete() {
        if (completed) {
            throw new TodoAlreadyCompletedException(id);
        }
        this.completed = true;
        this.updatedAt = Instant.now();
    }
}
