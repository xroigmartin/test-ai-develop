package xroigmartin.test_ia_develop.application.usecase;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
class GetAllTodosServiceTest {

    @Mock
    private TodoRepositoryPort repositoryPort;

    private GetAllTodosService service;

    @BeforeEach
    void setUp() {
        service = new GetAllTodosService(repositoryPort);
    }

    @Test
    void should_return_all_todos() {
        var todo1 = Todo.create(TodoId.newId(), TodoTitle.of("Title 1"), null);
        var todo2 = Todo.create(TodoId.newId(), TodoTitle.of("Title 2"), "Desc");
        when(repositoryPort.findAll()).thenReturn(List.of(todo1, todo2));

        var result = service.execute();

        assertThat(result).hasSize(2).containsExactly(todo1, todo2);
        verify(repositoryPort).findAll();
    }

    @Test
    void should_return_empty_list_when_no_todos() {
        when(repositoryPort.findAll()).thenReturn(List.of());

        var result = service.execute();

        assertThat(result).isEmpty();
    }
}
