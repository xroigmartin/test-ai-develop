package xroigmartin.test_ia_develop.infrastructure.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepositoryPort;
import xroigmartin.test_ia_develop.infrastructure.persistence.mapper.TodoPersistenceMapper;

import java.util.Optional;

@Repository
public class TodoRepositoryAdapter implements TodoRepositoryPort {

    private final TodoJpaRepository jpaRepository;

    public TodoRepositoryAdapter(TodoJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Todo save(Todo todo) {
        var entity = TodoPersistenceMapper.toEntity(todo);
        var saved = jpaRepository.save(entity);
        return TodoPersistenceMapper.toDomain(saved);
    }

    @Override
    public Optional<Todo> findById(Long id) {
        return jpaRepository.findById(id).map(TodoPersistenceMapper::toDomain);
    }

    @Override
    public Page<Todo> findAll(Boolean completed, Pageable pageable) {
        if (completed != null) {
            return jpaRepository.findByCompleted(completed, pageable).map(TodoPersistenceMapper::toDomain);
        }
        return jpaRepository.findAll(pageable).map(TodoPersistenceMapper::toDomain);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }
}
