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
import xroigmartin.test_ia_develop.domain.port.out.TodoRepositoryPort;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetTodoByIdServiceTest {

    @Mock
    private TodoRepositoryPort repositoryPort;

    private GetTodoByIdService service;

    @BeforeEach
    void setUp() {
        service = new GetTodoByIdService(repositoryPort);
    }

    @Test
    void should_return_todo_when_found() {
        var id = TodoId.newId();
        var todo = Todo.create(id, TodoTitle.of("Title"), null);
        when(repositoryPort.findById(id)).thenReturn(Optional.of(todo));

        var result = service.execute(id);

        assertThat(result).isEqualTo(todo);
        verify(repositoryPort).findById(id);
    }

    @Test
    void should_throw_when_todo_not_found() {
        var id = TodoId.newId();
        when(repositoryPort.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.execute(id))
                .isInstanceOf(TodoNotFoundException.class)
                .hasMessageContaining(id.value());
    }
}
