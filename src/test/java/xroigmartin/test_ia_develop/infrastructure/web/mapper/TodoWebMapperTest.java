package xroigmartin.test_ia_develop.infrastructure.web.mapper;

import org.junit.jupiter.api.Test;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.domain.model.TodoTitle;
import xroigmartin.test_ia_develop.infrastructure.web.dto.CreateTodoRequest;
import xroigmartin.test_ia_develop.infrastructure.web.dto.TodoResponse;

import static org.assertj.core.api.Assertions.assertThat;

class TodoWebMapperTest {

    @Test
    void should_map_todo_to_response() {
        var id = TodoId.newId();
        var todo = Todo.create(id, TodoTitle.of("Buy groceries"), "Get milk");

        var response = TodoWebMapper.toResponse(todo);

        assertThat(response.id()).isEqualTo(id.value());
        assertThat(response.title()).isEqualTo("Buy groceries");
        assertThat(response.description()).isEqualTo("Get milk");
        assertThat(response.completed()).isFalse();
        assertThat(response.createdAt()).isEqualTo(todo.getCreatedAt());
        assertThat(response.updatedAt()).isEqualTo(todo.getUpdatedAt());
    }

    @Test
    void should_map_completed_todo_to_response() {
        var todo = Todo.create(TodoId.newId(), TodoTitle.of("Task"), null);
        todo.complete();

        var response = TodoWebMapper.toResponse(todo);

        assertThat(response.completed()).isTrue();
        assertThat(response.description()).isNull();
    }

    @Test
    void should_map_create_request_to_command() {
        var request = new CreateTodoRequest("Buy groceries", "Get milk");

        var command = TodoWebMapper.toCreateCommand(request);

        assertThat(command.title().value()).isEqualTo("Buy groceries");
        assertThat(command.description()).isEqualTo("Get milk");
    }

    @Test
    void should_map_create_request_without_description() {
        var request = new CreateTodoRequest("Task", null);

        var command = TodoWebMapper.toCreateCommand(request);

        assertThat(command.description()).isNull();
    }
}
