package xroigmartin.test_ia_develop.application.usecase;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.domain.model.TodoNotFoundException;
import xroigmartin.test_ia_develop.domain.model.TodoTitle;
import xroigmartin.test_ia_develop.domain.port.in.CreateTodoCommand;
import xroigmartin.test_ia_develop.domain.port.in.UpdateTodoCommand;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepositoryPort;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TodoServiceTest {

    @Mock
    private TodoRepositoryPort repository;

    @InjectMocks
    private TodoService service;

    @Test
    void should_return_all_todos_when_get_all_called() {
        var todo = Todo.create(TodoId.generate(), new TodoTitle("Test"), null);
        when(repository.findAll()).thenReturn(List.of(todo));

        var result = service.getAllTodos();

        assertThat(result).hasSize(1);
        verify(repository).findAll();
    }

    @Test
    void should_return_empty_list_when_no_todos_exist() {
        when(repository.findAll()).thenReturn(List.of());

        var result = service.getAllTodos();

        assertThat(result).isEmpty();
    }

    @Test
    void should_return_todo_when_found_by_id() {
        var id = TodoId.generate();
        var todo = Todo.create(id, new TodoTitle("Test"), null);
        when(repository.findById(id)).thenReturn(Optional.of(todo));

        var result = service.getTodoById(id);

        assertThat(result.id()).isEqualTo(id);
    }

    @Test
    void should_throw_not_found_when_todo_does_not_exist() {
        var id = TodoId.generate();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getTodoById(id))
                .isInstanceOf(TodoNotFoundException.class);
    }

    @Test
    void should_create_todo_with_pending_state_when_command_is_valid() {
        var command = new CreateTodoCommand("Nueva tarea", "Descripción");
        var savedTodo = Todo.create(TodoId.generate(), new TodoTitle("Nueva tarea"), "Descripción");
        when(repository.save(any(Todo.class))).thenReturn(savedTodo);

        var result = service.createTodo(command);

        assertThat(result.title().value()).isEqualTo("Nueva tarea");
        assertThat(result.isCompleted()).isFalse();
        verify(repository).save(any(Todo.class));
    }

    @Test
    void should_update_title_and_description_when_update_command_is_valid() {
        var id = TodoId.generate();
        var existing = Todo.create(id, new TodoTitle("Original"), "Desc original");
        var command = new UpdateTodoCommand(id, "Actualizada", "Nueva desc");
        when(repository.findById(id)).thenReturn(Optional.of(existing));
        when(repository.save(any(Todo.class))).thenAnswer(inv -> inv.getArgument(0));

        var result = service.updateTodo(command);

        assertThat(result.title().value()).isEqualTo("Actualizada");
        assertThat(result.description()).isEqualTo("Nueva desc");
        assertThat(result.isCompleted()).isFalse();
    }

    @Test
    void should_throw_not_found_when_updating_non_existent_todo() {
        var id = TodoId.generate();
        var command = new UpdateTodoCommand(id, "Título", null);
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.updateTodo(command))
                .isInstanceOf(TodoNotFoundException.class);
    }

    @Test
    void should_mark_todo_as_completed_when_complete_called() {
        var id = TodoId.generate();
        var existing = Todo.create(id, new TodoTitle("Test"), null);
        when(repository.findById(id)).thenReturn(Optional.of(existing));
        when(repository.save(any(Todo.class))).thenAnswer(inv -> inv.getArgument(0));

        var result = service.completeTodo(id);

        assertThat(result.isCompleted()).isTrue();
        verify(repository).save(any(Todo.class));
    }

    @Test
    void should_throw_not_found_when_completing_non_existent_todo() {
        var id = TodoId.generate();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.completeTodo(id))
                .isInstanceOf(TodoNotFoundException.class);
    }

    @Test
    void should_delete_todo_when_id_exists() {
        var id = TodoId.generate();
        var existing = Todo.create(id, new TodoTitle("Test"), null);
        when(repository.findById(id)).thenReturn(Optional.of(existing));

        service.deleteTodo(id);

        verify(repository).deleteById(id);
    }

    @Test
    void should_throw_not_found_when_deleting_non_existent_todo() {
        var id = TodoId.generate();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.deleteTodo(id))
                .isInstanceOf(TodoNotFoundException.class);
    }
}
