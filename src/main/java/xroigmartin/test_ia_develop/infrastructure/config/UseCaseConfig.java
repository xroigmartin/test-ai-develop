package xroigmartin.test_ia_develop.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import xroigmartin.test_ia_develop.application.usecase.*;
import xroigmartin.test_ia_develop.domain.port.in.*;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepositoryPort;

@Configuration
public class UseCaseConfig {

    @Bean
    public GetAllTodosUseCase getAllTodosUseCase(TodoRepositoryPort repositoryPort) {
        return new GetAllTodosService(repositoryPort);
    }

    @Bean
    public GetTodoByIdUseCase getTodoByIdUseCase(TodoRepositoryPort repositoryPort) {
        return new GetTodoByIdService(repositoryPort);
    }

    @Bean
    public CreateTodoUseCase createTodoUseCase(TodoRepositoryPort repositoryPort) {
        return new CreateTodoService(repositoryPort);
    }

    @Bean
    public UpdateTodoUseCase updateTodoUseCase(TodoRepositoryPort repositoryPort) {
        return new UpdateTodoService(repositoryPort);
    }

    @Bean
    public CompleteTodoUseCase completeTodoUseCase(TodoRepositoryPort repositoryPort) {
        return new CompleteTodoService(repositoryPort);
    }

    @Bean
    public DeleteTodoUseCase deleteTodoUseCase(TodoRepositoryPort repositoryPort) {
        return new DeleteTodoService(repositoryPort);
    }
}
