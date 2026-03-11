package xroigmartin.test_ia_develop.domain.model;

import org.junit.jupiter.api.Test;
import xroigmartin.test_ia_develop.domain.exception.TodoAlreadyCompletedException;

import static org.assertj.core.api.Assertions.*;

class TodoTest {

    @Test
    void should_create_todo_with_default_not_completed() {
        var id = TodoId.newId();
        var title = TodoTitle.of("Buy groceries");

        var todo = Todo.create(id, title, "Get milk and eggs");

        assertThat(todo.getId()).isEqualTo(id);
        assertThat(todo.getTitle()).isEqualTo(title);
        assertThat(todo.getDescription()).isEqualTo("Get milk and eggs");
        assertThat(todo.isCompleted()).isFalse();
        assertThat(todo.getCreatedAt()).isNotNull();
        assertThat(todo.getUpdatedAt()).isNotNull();
    }

    @Test
    void should_create_todo_without_description() {
        var todo = Todo.create(TodoId.newId(), TodoTitle.of("Task"), null);

        assertThat(todo.getDescription()).isNull();
    }

    @Test
    void should_complete_a_pending_todo() {
        var todo = Todo.create(TodoId.newId(), TodoTitle.of("Task"), null);

        todo.complete();

        assertThat(todo.isCompleted()).isTrue();
    }

    @Test
    void should_throw_when_completing_already_completed_todo() {
        var todo = Todo.create(TodoId.newId(), TodoTitle.of("Task"), null);
        todo.complete();

        assertThatThrownBy(todo::complete)
                .isInstanceOf(TodoAlreadyCompletedException.class);
    }

    @Test
    void should_update_updatedAt_when_completing() throws InterruptedException {
        var todo = Todo.create(TodoId.newId(), TodoTitle.of("Task"), null);
        var beforeCompletion = todo.getUpdatedAt();

        Thread.sleep(1);
        todo.complete();

        assertThat(todo.getUpdatedAt()).isAfterOrEqualTo(beforeCompletion);
    }

    @Test
    void should_be_equal_when_same_id() {
        var id = TodoId.newId();
        var todo1 = Todo.create(id, TodoTitle.of("Title 1"), null);
        var todo2 = Todo.create(id, TodoTitle.of("Title 2"), null);

        assertThat(todo1).isEqualTo(todo2);
    }

    @Test
    void should_update_title_and_description() throws InterruptedException {
        var todo = Todo.create(TodoId.newId(), TodoTitle.of("Old title"), "Old desc");
        var newTitle = TodoTitle.of("New title");

        Thread.sleep(1);
        todo.update(newTitle, "New description");

        assertThat(todo.getTitle()).isEqualTo(newTitle);
        assertThat(todo.getDescription()).isEqualTo("New description");
        assertThat(todo.getUpdatedAt()).isAfterOrEqualTo(todo.getCreatedAt());
    }

    @Test
    void should_update_with_null_description() {
        var todo = Todo.create(TodoId.newId(), TodoTitle.of("Title"), "Some desc");

        todo.update(TodoTitle.of("New title"), null);

        assertThat(todo.getDescription()).isNull();
    }
}
