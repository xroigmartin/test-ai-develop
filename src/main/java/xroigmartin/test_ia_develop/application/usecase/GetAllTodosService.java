package xroigmartin.test_ia_develop.application.usecase;

import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.port.in.GetAllTodosUseCase;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepositoryPort;

import java.util.List;

public class GetAllTodosService implements GetAllTodosUseCase {

    private final TodoRepositoryPort repositoryPort;

    public GetAllTodosService(TodoRepositoryPort repositoryPort) {
        this.repositoryPort = repositoryPort;
    }

    @Override
    public List<Todo> execute() {
        return repositoryPort.findAll();
    }
}
