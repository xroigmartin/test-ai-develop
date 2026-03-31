package xroigmartin.test_ia_develop.infrastructure.persistence.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import xroigmartin.test_ia_develop.infrastructure.persistence.entity.TodoJpaEntity;

public interface TodoJpaRepository extends JpaRepository<TodoJpaEntity, Long> {

    Page<TodoJpaEntity> findByCompleted(boolean completed, Pageable pageable);
}
