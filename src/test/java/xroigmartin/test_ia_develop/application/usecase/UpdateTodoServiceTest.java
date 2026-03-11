package xroigmartin.test_ia_develop.application.usecase;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import xroigmartin.test_ia_develop.domain.exception.TodoNotFoundException;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.domain.model.TodoTitle;
import xroigmartin.test_ia_develop.domain.port.in.UpdateTodoCommand;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepositoryPort;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UpdateTodoServiceTest {

    @Mock
    private TodoRepositoryPort repositoryPort;

    private UpdateTodoService service;

    @BeforeEach
    void setUp() {
        service = new UpdateTodoService(repositoryPort);
    }

    @Test
    void should_update_todo_title_and_description() {
        var id = TodoId.newId();
        var todo = Todo.create(id, TodoTitle.of("Old title"), "Old desc");
        var newTitle = TodoTitle.of("New title");
        var command = new UpdateTodoCommand(id, newTitle, "New desc");
        when(repositoryPort.findById(id)).thenReturn(Optional.of(todo));
        when(repositoryPort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var result = service.execute(command);

        assertThat(result.getTitle()).isEqualTo(newTitle);
        assertThat(result.getDescription()).isEqualTo("New desc");
        verify(repositoryPort).save(todo);
    }

    @Test
    void should_throw_when_todo_not_found() {
        var id = TodoId.newId();
        var command = new UpdateTodoCommand(id, TodoTitle.of("Title"), null);
        when(repositoryPort.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.execute(command))
                .isInstanceOf(TodoNotFoundException.class)
                .hasMessageContaining(id.value());
    }
}
