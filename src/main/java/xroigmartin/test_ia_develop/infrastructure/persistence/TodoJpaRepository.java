package xroigmartin.test_ia_develop.infrastructure.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import xroigmartin.test_ia_develop.infrastructure.persistence.entity.TodoEntity;

public interface TodoJpaRepository extends JpaRepository<TodoEntity, Long> {

    Page<TodoEntity> findByCompleted(boolean completed, Pageable pageable);
}
