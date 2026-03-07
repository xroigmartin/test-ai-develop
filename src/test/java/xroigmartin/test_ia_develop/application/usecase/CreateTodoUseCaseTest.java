package xroigmartin.test_ia_develop.application.usecase;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.port.in.command.CreateTodoCommand;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepositoryPort;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateTodoUseCaseTest {

    @Mock
    private TodoRepositoryPort todoRepositoryPort;

    @InjectMocks
    private CreateTodoUseCaseImpl createTodoUseCase;

    @Test
    void should_create_todo_when_valid_command() {
        var command = new CreateTodoCommand("Aprender hexagonal", "Practicar arquitectura");
        when(todoRepositoryPort.save(any(Todo.class))).thenAnswer(inv -> inv.getArgument(0));

        var result = createTodoUseCase.execute(command);

        assertThat(result.getTitle().value()).isEqualTo("Aprender hexagonal");
        assertThat(result.getDescription()).contains("Practicar arquitectura");
        assertThat(result.isCompleted()).isFalse();
        assertThat(result.getId()).isNotNull();
        verify(todoRepositoryPort).save(any(Todo.class));
    }

    @Test
    void should_create_todo_without_description() {
        var command = new CreateTodoCommand("Tarea sin descripción", null);
        when(todoRepositoryPort.save(any(Todo.class))).thenAnswer(inv -> inv.getArgument(0));

        var result = createTodoUseCase.execute(command);

        assertThat(result.getDescription()).isEmpty();
    }
}
