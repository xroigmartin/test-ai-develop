package xroigmartin.test_ia_develop.infrastructure.persistence;

import org.springframework.stereotype.Repository;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepositoryPort;
import xroigmartin.test_ia_develop.infrastructure.persistence.mapper.TodoPersistenceMapper;

import java.util.List;
import java.util.Optional;

@Repository
public class TodoRepositoryAdapter implements TodoRepositoryPort {

    private final TodoJpaRepository todoJpaRepository;
    private final TodoPersistenceMapper todoMapper;

    public TodoRepositoryAdapter(TodoJpaRepository todoJpaRepository, TodoPersistenceMapper todoMapper) {
        this.todoJpaRepository = todoJpaRepository;
        this.todoMapper = todoMapper;
    }

    @Override
    public Todo save(Todo todo) {
        return todoMapper.toDomain(todoJpaRepository.save(todoMapper.toJpaEntity(todo)));
    }

    @Override
    public Optional<Todo> findById(TodoId id) {
        return todoJpaRepository.findById(id.value()).map(todoMapper::toDomain);
    }

    @Override
    public List<Todo> findAll() {
        return todoJpaRepository.findAll().stream().map(todoMapper::toDomain).toList();
    }

    @Override
    public void deleteById(TodoId id) {
        todoJpaRepository.deleteById(id.value());
    }
}
