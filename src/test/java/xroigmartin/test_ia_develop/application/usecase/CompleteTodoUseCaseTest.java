package xroigmartin.test_ia_develop.application.usecase;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import xroigmartin.test_ia_develop.domain.exception.TodoAlreadyCompletedException;
import xroigmartin.test_ia_develop.domain.exception.TodoNotFoundException;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.domain.model.TodoTitle;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepositoryPort;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CompleteTodoUseCaseTest {

    @Mock
    private TodoRepositoryPort todoRepositoryPort;

    @InjectMocks
    private CompleteTodoUseCaseImpl completeTodoUseCase;

    @Test
    void should_complete_todo_when_pending() {
        var id = UUID.randomUUID();
        var todo = Todo.create(new TodoId(id), new TodoTitle("Tarea pendiente"), null);
        when(todoRepositoryPort.findById(new TodoId(id))).thenReturn(Optional.of(todo));
        when(todoRepositoryPort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var result = completeTodoUseCase.execute(id.toString());

        assertThat(result.isCompleted()).isTrue();
        verify(todoRepositoryPort).save(todo);
    }

    @Test
    void should_throw_TodoAlreadyCompletedException_when_already_completed() {
        var id = UUID.randomUUID();
        var todo = Todo.create(new TodoId(id), new TodoTitle("Tarea"), null);
        todo.complete();
        when(todoRepositoryPort.findById(new TodoId(id))).thenReturn(Optional.of(todo));

        assertThatThrownBy(() -> completeTodoUseCase.execute(id.toString()))
                .isInstanceOf(TodoAlreadyCompletedException.class);
    }

    @Test
    void should_throw_TodoNotFoundException_when_not_exists() {
        var id = UUID.randomUUID();
        when(todoRepositoryPort.findById(new TodoId(id))).thenReturn(Optional.empty());

        assertThatThrownBy(() -> completeTodoUseCase.execute(id.toString()))
                .isInstanceOf(TodoNotFoundException.class);
    }
}
