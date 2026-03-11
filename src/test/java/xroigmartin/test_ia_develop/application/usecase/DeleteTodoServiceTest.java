package xroigmartin.test_ia_develop.application.usecase;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import xroigmartin.test_ia_develop.domain.exception.TodoNotFoundException;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepositoryPort;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DeleteTodoServiceTest {

    @Mock
    private TodoRepositoryPort repositoryPort;

    private DeleteTodoService service;

    @BeforeEach
    void setUp() {
        service = new DeleteTodoService(repositoryPort);
    }

    @Test
    void should_delete_existing_todo() {
        var id = TodoId.newId();
        when(repositoryPort.existsById(id)).thenReturn(true);

        assertThatNoException().isThrownBy(() -> service.execute(id));

        verify(repositoryPort).deleteById(id);
    }

    @Test
    void should_throw_when_todo_not_found() {
        var id = TodoId.newId();
        when(repositoryPort.existsById(id)).thenReturn(false);

        assertThatThrownBy(() -> service.execute(id))
                .isInstanceOf(TodoNotFoundException.class)
                .hasMessageContaining(id.value());
    }
}
