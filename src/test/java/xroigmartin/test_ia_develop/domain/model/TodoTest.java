package xroigmartin.test_ia_develop.domain.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TodoTest {

    @Test
    void shouldCreateTodoWithTitleAndDescription() {
        Todo todo = Todo.create("Comprar leche", "Sin lactosa");

        assertThat(todo.getTitle()).isEqualTo("Comprar leche");
        assertThat(todo.getDescription()).isEqualTo("Sin lactosa");
        assertThat(todo.isCompleted()).isFalse();
        assertThat(todo.getId()).isNull();
        assertThat(todo.getCreatedAt()).isNull();
        assertThat(todo.getUpdatedAt()).isNull();
    }

    @Test
    void shouldCreateTodoWithNullDescription() {
        Todo todo = Todo.create("Comprar leche", null);

        assertThat(todo.getDescription()).isNull();
    }

    @Test
    void shouldThrowWhenTitleIsNull() {
        assertThatThrownBy(() -> Todo.create(null, "desc"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("blank");
    }

    @Test
    void shouldThrowWhenTitleIsBlank() {
        assertThatThrownBy(() -> Todo.create("   ", "desc"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("blank");
    }

    @Test
    void shouldThrowWhenTitleExceeds100Characters() {
        String longTitle = "a".repeat(101);
        assertThatThrownBy(() -> Todo.create(longTitle, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("100");
    }

    @Test
    void shouldThrowWhenDescriptionExceeds500Characters() {
        String longDesc = "a".repeat(501);
        assertThatThrownBy(() -> Todo.create("Valid title", longDesc))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("500");
    }

    @Test
    void shouldMarkTodoAsCompleted() {
        Todo todo = Todo.create("Comprar leche", null);

        todo.markAsCompleted();

        assertThat(todo.isCompleted()).isTrue();
    }

    @Test
    void shouldUpdateTitle() {
        Todo todo = Todo.create("Título original", null);

        todo.updateTitle("Comprar pan");

        assertThat(todo.getTitle()).isEqualTo("Comprar pan");
    }

    @Test
    void shouldThrowWhenUpdatingTitleToBlank() {
        Todo todo = Todo.create("Título original", null);

        assertThatThrownBy(() -> todo.updateTitle(""))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldUpdateDescription() {
        Todo todo = Todo.create("Título", "Descripción original");

        todo.updateDescription("Nueva descripción");

        assertThat(todo.getDescription()).isEqualTo("Nueva descripción");
    }
}
