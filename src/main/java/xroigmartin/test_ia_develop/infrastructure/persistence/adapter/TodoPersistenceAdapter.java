package xroigmartin.test_ia_develop.infrastructure.persistence.adapter;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepository;
import xroigmartin.test_ia_develop.infrastructure.persistence.entity.TodoJpaEntity;
import xroigmartin.test_ia_develop.infrastructure.persistence.mapper.TodoPersistenceMapper;
import xroigmartin.test_ia_develop.infrastructure.persistence.repository.TodoJpaRepository;

import java.util.Optional;

@Component
public class TodoPersistenceAdapter implements TodoRepository {

    private final TodoJpaRepository jpaRepository;
    private final TodoPersistenceMapper mapper;

    public TodoPersistenceAdapter(TodoJpaRepository jpaRepository, TodoPersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Todo save(Todo todo) {
        TodoJpaEntity entity = mapper.toEntity(todo);
        TodoJpaEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Todo> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Page<Todo> findAll(Boolean completed, Pageable pageable) {
        if (completed != null) {
            return jpaRepository.findByCompleted(completed, pageable).map(mapper::toDomain);
        }
        return jpaRepository.findAll(pageable).map(mapper::toDomain);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return jpaRepository.existsById(id);
    }
}
