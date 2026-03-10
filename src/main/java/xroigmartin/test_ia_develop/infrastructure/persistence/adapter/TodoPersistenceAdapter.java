package xroigmartin.test_ia_develop.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepositoryPort;
import xroigmartin.test_ia_develop.infrastructure.persistence.mapper.TodoPersistenceMapper;
import xroigmartin.test_ia_develop.infrastructure.persistence.repository.TodoJpaRepository;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class TodoPersistenceAdapter implements TodoRepositoryPort {

    private final TodoJpaRepository jpaRepository;

    @Override
    public Todo save(Todo todo) {
        var entity = TodoPersistenceMapper.toEntity(todo);
        var saved = jpaRepository.save(entity);
        return TodoPersistenceMapper.toDomain(saved);
    }

    @Override
    public Optional<Todo> findById(TodoId id) {
        return jpaRepository.findById(id.value())
                .map(TodoPersistenceMapper::toDomain);
    }

    @Override
    public List<Todo> findAll() {
        return jpaRepository.findAll().stream()
                .map(TodoPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public void deleteById(TodoId id) {
        jpaRepository.deleteById(id.value());
    }

    @Override
    public boolean existsById(TodoId id) {
        return jpaRepository.existsById(id.value());
    }
}
