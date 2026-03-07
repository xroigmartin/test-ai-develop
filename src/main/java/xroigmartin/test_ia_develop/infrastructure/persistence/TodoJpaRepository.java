package xroigmartin.test_ia_develop.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import xroigmartin.test_ia_develop.infrastructure.persistence.entity.TodoJpaEntity;

import java.util.UUID;

public interface TodoJpaRepository extends JpaRepository<TodoJpaEntity, UUID> {
}
