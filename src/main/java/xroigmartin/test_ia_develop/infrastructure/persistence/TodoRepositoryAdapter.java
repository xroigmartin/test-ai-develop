package xroigmartin.test_ia_develop.infrastructure.persistence;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.domain.model.TodoTitle;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepositoryPort;
import xroigmartin.test_ia_develop.infrastructure.persistence.entity.TodoEntity;

import java.util.List;
import java.util.Optional;

@Component
public class TodoRepositoryAdapter implements TodoRepositoryPort {

    private final TodoJpaRepository jpaRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public TodoRepositoryAdapter(TodoJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    @Transactional
    public Todo save(Todo todo) {
        var existing = entityManager.find(TodoEntity.class, todo.id().value());
        if (existing == null) {
            var entity = toEntity(todo);
            entityManager.persist(entity);
            return toDomain(entity);
        } else {
            existing.setTitle(todo.title().value());
            existing.setDescription(todo.description());
            existing.setCompleted(todo.isCompleted());
            existing.setUpdatedAt(todo.updatedAt());
            return toDomain(existing);
        }
    }

    @Override
    public Optional<Todo> findById(TodoId id) {
        return jpaRepository.findById(id.value()).map(this::toDomain);
    }

    @Override
    public List<Todo> findAll() {
        return jpaRepository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public void deleteById(TodoId id) {
        jpaRepository.deleteById(id.value());
    }

    private TodoEntity toEntity(Todo todo) {
        return TodoEntity.builder()
                .id(todo.id().value())
                .title(todo.title().value())
                .description(todo.description())
                .completed(todo.isCompleted())
                .createdAt(todo.createdAt())
                .updatedAt(todo.updatedAt())
                .build();
    }

    private Todo toDomain(TodoEntity entity) {
        return Todo.reconstitute(
                new TodoId(entity.getId()),
                new TodoTitle(entity.getTitle()),
                entity.getDescription(),
                entity.isCompleted(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
