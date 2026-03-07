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
import xroigmartin.test_ia_develop.domain.port.out.TodoRepositoryPort;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DeleteTodoUseCaseTest {

    @Mock
    private TodoRepositoryPort todoRepositoryPort;

    @InjectMocks
    private DeleteTodoUseCaseImpl deleteTodoUseCase;

    @Test
    void should_delete_todo_when_exists() {
        var id = UUID.randomUUID();
        var todo = Todo.create(new TodoId(id), new TodoTitle("Tarea"), null);
        when(todoRepositoryPort.findById(new TodoId(id))).thenReturn(Optional.of(todo));

        deleteTodoUseCase.execute(id.toString());

        verify(todoRepositoryPort).deleteById(new TodoId(id));
    }

    @Test
    void should_throw_TodoNotFoundException_when_not_exists() {
        var id = UUID.randomUUID();
        when(todoRepositoryPort.findById(new TodoId(id))).thenReturn(Optional.empty());

        assertThatThrownBy(() -> deleteTodoUseCase.execute(id.toString()))
                .isInstanceOf(TodoNotFoundException.class);
    }
}
