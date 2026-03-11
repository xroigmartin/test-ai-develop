package xroigmartin.test_ia_develop.application.usecase;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoTitle;
import xroigmartin.test_ia_develop.domain.port.in.CreateTodoCommand;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepositoryPort;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateTodoServiceTest {

    @Mock
    private TodoRepositoryPort repositoryPort;

    private CreateTodoService service;

    @BeforeEach
    void setUp() {
        service = new CreateTodoService(repositoryPort);
    }

    @Test
    void should_create_and_save_todo() {
        var title = TodoTitle.of("Buy groceries");
        var command = new CreateTodoCommand(title, "Get milk and eggs");
        when(repositoryPort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var result = service.execute(command);

        assertThat(result.getTitle()).isEqualTo(title);
        assertThat(result.getDescription()).isEqualTo("Get milk and eggs");
        assertThat(result.isCompleted()).isFalse();
        assertThat(result.getId()).isNotNull();
        verify(repositoryPort).save(result);
    }

    @Test
    void should_create_todo_without_description() {
        var command = new CreateTodoCommand(TodoTitle.of("Task"), null);
        when(repositoryPort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var result = service.execute(command);

        assertThat(result.getDescription()).isNull();
    }

    @Test
    void should_assign_new_id_to_created_todo() {
        var command = new CreateTodoCommand(TodoTitle.of("Task"), null);
        when(repositoryPort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var result1 = service.execute(command);
        var result2 = service.execute(command);

        assertThat(result1.getId()).isNotEqualTo(result2.getId());
    }
}
