package xroigmartin.test_ia_develop.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import xroigmartin.test_ia_develop.entity.Todo;

import java.util.List;

public interface TodoRepository extends JpaRepository<Todo, Long> {

    List<Todo> findByCompleted(boolean completed);

    Page<Todo> findByCompleted(boolean completed, Pageable pageable);
}
