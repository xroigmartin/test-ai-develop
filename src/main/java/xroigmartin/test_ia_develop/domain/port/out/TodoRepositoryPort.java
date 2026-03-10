package xroigmartin.test_ia_develop.domain.port.out;

import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoId;

import java.util.List;
import java.util.Optional;

public interface TodoRepositoryPort {

    Todo save(Todo todo);

    Optional<Todo> findById(TodoId id);

    List<Todo> findAll();

    void deleteById(TodoId id);

    boolean existsById(TodoId id);
}
