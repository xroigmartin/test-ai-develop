package xroigmartin.test_ia_develop.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import xroigmartin.test_ia_develop.infrastructure.persistence.entity.TodoEntity;

import java.util.UUID;

public interface TodoJpaRepository extends JpaRepository<TodoEntity, UUID> {
}
