package xroigmartin.test_ia_develop.infrastructure.web.mapper;

import org.junit.jupiter.api.Test;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.infrastructure.web.dto.TodoResponse;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class TodoWebMapperTest {

    private final TodoWebMapper mapper = new TodoWebMapper();

    @Test
    void shouldMapDomainToResponse() {
        Todo todo = Todo.create("Comprar leche", "Sin lactosa");
        todo.setId(new TodoId(1L));
        LocalDateTime now = LocalDateTime.now();
        todo.setCreatedAt(now);
        todo.setUpdatedAt(now);

        TodoResponse response = mapper.toResponse(todo);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.title()).isEqualTo("Comprar leche");
        assertThat(response.description()).isEqualTo("Sin lactosa");
        assertThat(response.completed()).isFalse();
        assertThat(response.createdAt()).isEqualTo(now);
    }

    @Test
    void shouldMapNullDescriptionToResponse() {
        Todo todo = Todo.create("Tarea", null);
        todo.setId(new TodoId(2L));

        TodoResponse response = mapper.toResponse(todo);

        assertThat(response.description()).isNull();
        assertThat(response.createdAt()).isNull();
        assertThat(response.updatedAt()).isNull();
    }

    @Test
    void shouldMapCompletedTodoToResponse() {
        Todo todo = Todo.create("Completada", null);
        todo.setId(new TodoId(3L));
        todo.markAsCompleted();

        TodoResponse response = mapper.toResponse(todo);

        assertThat(response.completed()).isTrue();
    }
}
