package xroigmartin.test_ia_develop.application.usecase;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import xroigmartin.test_ia_develop.domain.exception.TodoAlreadyCompletedException;
import xroigmartin.test_ia_develop.domain.exception.TodoNotFoundException;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.domain.model.TodoTitle;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepositoryPort;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CompleteTodoServiceTest {

    @Mock
    private TodoRepositoryPort repositoryPort;

    private CompleteTodoService service;

    @BeforeEach
    void setUp() {
        service = new CompleteTodoService(repositoryPort);
    }

    @Test
    void should_complete_pending_todo() {
        var id = TodoId.newId();
        var todo = Todo.create(id, TodoTitle.of("Task"), null);
        when(repositoryPort.findById(id)).thenReturn(Optional.of(todo));
        when(repositoryPort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var result = service.execute(id);

        assertThat(result.isCompleted()).isTrue();
        verify(repositoryPort).save(todo);
    }

    @Test
    void should_throw_when_todo_not_found() {
        var id = TodoId.newId();
        when(repositoryPort.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.execute(id))
                .isInstanceOf(TodoNotFoundException.class);
    }

    @Test
    void should_throw_when_todo_already_completed() {
        var id = TodoId.newId();
        var todo = Todo.create(id, TodoTitle.of("Task"), null);
        todo.complete();
        when(repositoryPort.findById(id)).thenReturn(Optional.of(todo));

        assertThatThrownBy(() -> service.execute(id))
                .isInstanceOf(TodoAlreadyCompletedException.class);
    }
}
