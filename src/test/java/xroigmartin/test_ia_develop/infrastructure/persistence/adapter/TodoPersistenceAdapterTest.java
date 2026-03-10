package xroigmartin.test_ia_develop.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.domain.model.TodoTitle;
import xroigmartin.test_ia_develop.infrastructure.persistence.mapper.TodoPersistenceMapper;
import xroigmartin.test_ia_develop.infrastructure.persistence.repository.TodoJpaRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TodoPersistenceAdapterTest {

    @Mock
    private TodoJpaRepository jpaRepository;

    @InjectMocks
    private TodoPersistenceAdapter adapter;

    @Test
    void should_save_todo_and_return_domain_object() {
        var todo = createSampleTodo();
        var entity = TodoPersistenceMapper.toEntity(todo);
        when(jpaRepository.save(any())).thenReturn(entity);

        var result = adapter.save(todo);

        assertThat(result.getId()).isEqualTo(todo.getId());
        assertThat(result.getTitle()).isEqualTo(todo.getTitle());
        verify(jpaRepository).save(any());
    }

    @Test
    void should_find_todo_by_id() {
        var todo = createSampleTodo();
        var entity = TodoPersistenceMapper.toEntity(todo);
        when(jpaRepository.findById(todo.getId().value())).thenReturn(Optional.of(entity));

        var result = adapter.findById(todo.getId());

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(todo.getId());
    }

    @Test
    void should_return_empty_when_todo_not_found() {
        var id = TodoId.newId();
        when(jpaRepository.findById(id.value())).thenReturn(Optional.empty());

        var result = adapter.findById(id);

        assertThat(result).isEmpty();
    }

    @Test
    void should_delete_todo_by_id() {
        var id = TodoId.newId();

        adapter.deleteById(id);

        verify(jpaRepository).deleteById(id.value());
    }

    @Test
    void should_check_if_todo_exists_and_return_true() {
        var id = TodoId.newId();
        when(jpaRepository.existsById(id.value())).thenReturn(true);

        var result = adapter.existsById(id);

        assertThat(result).isTrue();
    }

    @Test
    void should_check_if_todo_exists_and_return_false() {
        var id = TodoId.newId();
        when(jpaRepository.existsById(id.value())).thenReturn(false);

        var result = adapter.existsById(id);

        assertThat(result).isFalse();
    }

    @Test
    void should_find_all_todos() {
        var todo = createSampleTodo();
        var entity = TodoPersistenceMapper.toEntity(todo);
        when(jpaRepository.findAll()).thenReturn(List.of(entity));

        var result = adapter.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo(todo.getId());
    }

    private Todo createSampleTodo() {
        return Todo.create(TodoId.newId(), TodoTitle.of("Sample Task"), "Description");
    }
}
