package xroigmartin.test_ia_develop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import xroigmartin.test_ia_develop.domain.Todo;

public interface TodoRepository extends JpaRepository<Todo, Long> {
}
