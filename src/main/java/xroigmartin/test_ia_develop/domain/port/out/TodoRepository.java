package xroigmartin.test_ia_develop.domain.port.out;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import xroigmartin.test_ia_develop.domain.model.Todo;

import java.util.Optional;

public interface TodoRepository {
    Todo save(Todo todo);
    Optional<Todo> findById(Long id);
    Page<Todo> findAll(Boolean completed, Pageable pageable);
    void deleteById(Long id);
    boolean existsById(Long id);
}
