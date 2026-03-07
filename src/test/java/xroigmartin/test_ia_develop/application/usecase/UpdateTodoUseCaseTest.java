package xroigmartin.test_ia_develop.application.usecase;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import xroigmartin.test_ia_develop.domain.exception.TodoNotFoundException;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.domain.model.TodoTitle;
import xroigmartin.test_ia_develop.domain.port.in.command.UpdateTodoCommand;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepositoryPort;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UpdateTodoUseCaseTest {

    @Mock
    private TodoRepositoryPort todoRepositoryPort;

    @InjectMocks
    private UpdateTodoUseCaseImpl updateTodoUseCase;

    @Test
    void should_update_todo_when_exists() {
        var id = UUID.randomUUID();
        var todo = Todo.create(new TodoId(id), new TodoTitle("Título original"), "Desc original");
        var command = new UpdateTodoCommand(id.toString(), "Título actualizado", "Nueva desc");
        when(todoRepositoryPort.findById(new TodoId(id))).thenReturn(Optional.of(todo));
        when(todoRepositoryPort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var result = updateTodoUseCase.execute(command);

        assertThat(result.getTitle().value()).isEqualTo("Título actualizado");
        assertThat(result.getDescription()).contains("Nueva desc");
    }

    @Test
    void should_throw_TodoNotFoundException_when_not_exists() {
        var id = UUID.randomUUID();
        var command = new UpdateTodoCommand(id.toString(), "Título", null);
        when(todoRepositoryPort.findById(new TodoId(id))).thenReturn(Optional.empty());

        assertThatThrownBy(() -> updateTodoUseCase.execute(command))
                .isInstanceOf(TodoNotFoundException.class);
    }
}
