package xroigmartin.test_ia_develop.infrastructure.persistence;

import org.springframework.stereotype.Repository;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepositoryPort;
import xroigmartin.test_ia_develop.infrastructure.exception.PersistenceException;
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
        try {
            return todoMapper.toDomain(todoJpaRepository.save(todoMapper.toJpaEntity(todo)));
        } catch (Exception e) {
            throw new PersistenceException("Error persisting todo with id: " + todo.getId(), e);
        }
    }

    @Override
    public Optional<Todo> findById(TodoId id) {
        try {
            return todoJpaRepository.findById(id.value()).map(todoMapper::toDomain);
        } catch (Exception e) {
            throw new PersistenceException("Error finding todo with id: " + id, e);
        }
    }

    @Override
    public List<Todo> findAll() {
        try {
            return todoJpaRepository.findAll().stream().map(todoMapper::toDomain).toList();
        } catch (Exception e) {
            throw new PersistenceException("Error retrieving all todos", e);
        }
    }

    @Override
    public void deleteById(TodoId id) {
        try {
            todoJpaRepository.deleteById(id.value());
        } catch (Exception e) {
            throw new PersistenceException("Error deleting todo with id: " + id, e);
        }
    }
}
