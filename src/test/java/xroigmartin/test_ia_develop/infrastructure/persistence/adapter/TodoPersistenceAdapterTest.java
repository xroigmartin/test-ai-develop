package xroigmartin.test_ia_develop.infrastructure.persistence.adapter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.infrastructure.persistence.entity.TodoJpaEntity;
import xroigmartin.test_ia_develop.infrastructure.persistence.mapper.TodoPersistenceMapper;
import xroigmartin.test_ia_develop.infrastructure.persistence.repository.TodoJpaRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TodoPersistenceAdapterTest {

    @Mock
    private TodoJpaRepository jpaRepository;

    private TodoPersistenceAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new TodoPersistenceAdapter(jpaRepository, new TodoPersistenceMapper());
    }

    @Test
    void shouldSaveAndReturnDomainTodo() {
        TodoJpaEntity savedEntity = new TodoJpaEntity();
        savedEntity.setId(1L);
        savedEntity.setTitle("Comprar leche");
        savedEntity.setCompleted(false);
        when(jpaRepository.save(any(TodoJpaEntity.class))).thenReturn(savedEntity);

        Todo result = adapter.save(Todo.create("Comprar leche", null));

        assertThat(result.getId().value()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("Comprar leche");
    }

    @Test
    void shouldFindTodoById() {
        TodoJpaEntity entity = new TodoJpaEntity();
        entity.setId(1L);
        entity.setTitle("Tarea");
        when(jpaRepository.findById(1L)).thenReturn(Optional.of(entity));

        Optional<Todo> result = adapter.findById(1L);

        assertThat(result).isPresent();
        assertThat(result.get().getId().value()).isEqualTo(1L);
    }

    @Test
    void shouldReturnEmptyWhenTodoNotFound() {
        when(jpaRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Todo> result = adapter.findById(99L);

        assertThat(result).isEmpty();
    }

    @Test
    void shouldFindAllWithoutFilter() {
        PageRequest pageable = PageRequest.of(0, 10);
        TodoJpaEntity entity = new TodoJpaEntity();
        entity.setId(1L);
        entity.setTitle("Tarea");
        when(jpaRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity)));

        Page<Todo> result = adapter.findAll(null, pageable);

        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    void shouldFindAllFilteredByCompleted() {
        PageRequest pageable = PageRequest.of(0, 10);
        TodoJpaEntity entity = new TodoJpaEntity();
        entity.setId(1L);
        entity.setTitle("Completada");
        entity.setCompleted(true);
        when(jpaRepository.findByCompleted(eq(true), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(entity)));

        Page<Todo> result = adapter.findAll(true, pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).isCompleted()).isTrue();
    }

    @Test
    void shouldDeleteById() {
        adapter.deleteById(1L);

        verify(jpaRepository).deleteById(1L);
    }

    @Test
    void shouldCheckExistsById() {
        when(jpaRepository.existsById(1L)).thenReturn(true);

        assertThat(adapter.existsById(1L)).isTrue();
    }
}
