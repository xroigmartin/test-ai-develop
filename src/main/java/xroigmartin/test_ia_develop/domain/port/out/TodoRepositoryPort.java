package xroigmartin.test_ia_develop.domain.port.out;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import xroigmartin.test_ia_develop.domain.model.Todo;

import java.util.Optional;

public interface TodoRepositoryPort {

    Todo save(Todo todo);

    Optional<Todo> findById(Long id);

    Page<Todo> findAll(Pageable pageable, Boolean completed);

    boolean existsById(Long id);

    void deleteById(Long id);
}
