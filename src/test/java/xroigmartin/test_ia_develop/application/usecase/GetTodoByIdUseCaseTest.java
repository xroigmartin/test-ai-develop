package xroigmartin.test_ia_develop.application.usecase;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import xroigmartin.test_ia_develop.application.exception.UseCaseExecutionException;
import xroigmartin.test_ia_develop.domain.exception.InvalidTodoIdException;
import xroigmartin.test_ia_develop.domain.exception.TodoNotFoundException;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.domain.model.TodoTitle;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepositoryPort;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetTodoByIdUseCaseTest {

    @Mock
    private TodoRepositoryPort todoRepositoryPort;

    @InjectMocks
    private GetTodoByIdUseCaseImpl getTodoByIdUseCase;

    @Test
    void should_return_todo_when_exists() {
        var id = UUID.randomUUID();
        var todo = Todo.create(new TodoId(id), new TodoTitle("Test"), null);
        when(todoRepositoryPort.findById(new TodoId(id))).thenReturn(Optional.of(todo));

        var result = getTodoByIdUseCase.execute(id.toString());

        assertThat(result.getId().value()).isEqualTo(id);
        assertThat(result.getTitle().value()).isEqualTo("Test");
    }

    @Test
    void should_throw_TodoNotFoundException_when_not_exists() {
        var id = UUID.randomUUID();
        when(todoRepositoryPort.findById(new TodoId(id))).thenReturn(Optional.empty());

        assertThatThrownBy(() -> getTodoByIdUseCase.execute(id.toString()))
                .isInstanceOf(TodoNotFoundException.class);
    }

    @Test
    void should_throw_InvalidTodoIdException_when_id_format_is_invalid() {
        assertThatThrownBy(() -> getTodoByIdUseCase.execute("not-a-valid-uuid"))
                .isInstanceOf(InvalidTodoIdException.class);
    }

    @Test
    void should_throw_UseCaseExecutionException_when_repository_fails() {
        var id = UUID.randomUUID();
        when(todoRepositoryPort.findById(new TodoId(id)))
                .thenThrow(new RuntimeException("Database connection failed"));

        assertThatThrownBy(() -> getTodoByIdUseCase.execute(id.toString()))
                .isInstanceOf(UseCaseExecutionException.class)
                .hasMessageContaining(id.toString());
    }
}
