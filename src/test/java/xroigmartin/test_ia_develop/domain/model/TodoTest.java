package xroigmartin.test_ia_develop.domain.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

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
}
