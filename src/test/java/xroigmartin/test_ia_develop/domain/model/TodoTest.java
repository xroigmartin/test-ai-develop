package xroigmartin.test_ia_develop.domain.model;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TodoTest {

    @Test
    void should_create_todo_with_false_completed_when_created() {
        var id = new TodoId(UUID.randomUUID());
        var title = new TodoTitle("Aprender hexagonal");

        var todo = Todo.create(id, title, "Practicar arquitectura");

        assertThat(todo.id()).isEqualTo(id);
        assertThat(todo.title()).isEqualTo(title);
        assertThat(todo.description()).isEqualTo("Practicar arquitectura");
        assertThat(todo.isCompleted()).isFalse();
        assertThat(todo.createdAt()).isNotNull();
        assertThat(todo.updatedAt()).isNotNull();
    }

    @Test
    void should_mark_as_completed_when_complete_called() {
        var todo = Todo.create(new TodoId(UUID.randomUUID()), new TodoTitle("Test"), null);

        var completed = todo.complete();

        assertThat(completed.isCompleted()).isTrue();
        assertThat(completed.updatedAt()).isAfterOrEqualTo(todo.updatedAt());
    }

    @Test
    void should_keep_id_and_title_after_complete() {
        var id = new TodoId(UUID.randomUUID());
        var title = new TodoTitle("Revisar PR");
        var todo = Todo.create(id, title, null);

        var completed = todo.complete();

        assertThat(completed.id()).isEqualTo(id);
        assertThat(completed.title()).isEqualTo(title);
    }

    @Test
    void should_throw_exception_when_title_is_blank() {
        assertThatThrownBy(() -> new TodoTitle(""))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("vacío");
    }

    @Test
    void should_throw_exception_when_title_exceeds_100_chars() {
        var longTitle = "a".repeat(101);
        assertThatThrownBy(() -> new TodoTitle(longTitle))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("100");
    }

    @Test
    void should_throw_exception_when_title_is_null() {
        assertThatThrownBy(() -> new TodoTitle(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void should_throw_exception_when_id_is_null() {
        assertThatThrownBy(() -> new TodoId(null))
                .isInstanceOf(NullPointerException.class);
    }
}
