package xroigmartin.test_ia_develop.domain.port.in;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import xroigmartin.test_ia_develop.domain.model.Todo;

public interface TodoService {

    Todo create(String title, String description);

    Todo findById(Long id);

    Page<Todo> findAll(Pageable pageable, Boolean completed);

    Todo update(Long id, String title, String description);

    Todo complete(Long id);

    void deleteById(Long id);
}
