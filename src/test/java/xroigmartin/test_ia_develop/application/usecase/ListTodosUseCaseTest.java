package xroigmartin.test_ia_develop.application.usecase;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.domain.model.TodoTitle;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepositoryPort;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListTodosUseCaseTest {

    @Mock
    private TodoRepositoryPort todoRepositoryPort;

    @InjectMocks
    private ListTodosUseCaseImpl listTodosUseCase;

    @Test
    void should_return_all_todos() {
        var todos = List.of(
                Todo.create(TodoId.generate(), new TodoTitle("Tarea 1"), null),
                Todo.create(TodoId.generate(), new TodoTitle("Tarea 2"), "Descripción")
        );
        when(todoRepositoryPort.findAll()).thenReturn(todos);

        var result = listTodosUseCase.execute();

        assertThat(result).hasSize(2);
        verify(todoRepositoryPort).findAll();
    }

    @Test
    void should_return_empty_list_when_no_todos() {
        when(todoRepositoryPort.findAll()).thenReturn(List.of());

        var result = listTodosUseCase.execute();

        assertThat(result).isEmpty();
    }
}
