package xroigmartin.test_ia_develop.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import xroigmartin.test_ia_develop.infrastructure.persistence.entity.TodoJpaEntity;

import java.util.List;

public interface TodoJpaRepository extends JpaRepository<TodoJpaEntity, String> {

    List<TodoJpaEntity> findByCompleted(boolean completed);
}
