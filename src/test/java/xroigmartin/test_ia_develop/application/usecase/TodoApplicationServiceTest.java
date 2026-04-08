package xroigmartin.test_ia_develop.application.usecase;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TodoApplicationServiceTest {

    @Mock
    private TodoRepository todoRepository;

    private TodoApplicationService service;

    @BeforeEach
    void setUp() {
        service = new TodoApplicationService(todoRepository);
    }

    @Test
    void shouldCreateTodo() {
        Todo saved = Todo.create("Comprar leche", "Sin lactosa");
        saved.setId(new TodoId(1L));
        when(todoRepository.save(any(Todo.class))).thenReturn(saved);

        Todo result = service.createTodo("Comprar leche", "Sin lactosa");

        assertThat(result.getId().value()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("Comprar leche");
        assertThat(result.isCompleted()).isFalse();
    }
}
