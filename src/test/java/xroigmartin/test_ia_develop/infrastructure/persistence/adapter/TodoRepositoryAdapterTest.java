package xroigmartin.test_ia_develop.infrastructure.persistence.adapter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import xroigmartin.test_ia_develop.domain.exception.TodoNotFoundException;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.infrastructure.persistence.entity.TodoJpaEntity;
import xroigmartin.test_ia_develop.infrastructure.persistence.repository.TodoJpaRepository;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Import(TodoRepositoryAdapter.class)
@DisplayName("TodoRepositoryAdapter tests")
class TodoRepositoryAdapterTest extends PostgresTestBase {

    @Autowired
    private TodoRepositoryAdapter sut;

    @Autowired
    private TodoJpaRepository repository;

    private static final LocalDateTime NOW = LocalDateTime.now();

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

    private TodoJpaEntity buildEntity(String title, boolean completed) {
        return TodoJpaEntity.builder()
                .title(title)
                .description("description")
                .completed(completed)
                .createdAt(NOW)
                .updatedAt(NOW)
                .build();
    }

    @Test
    @DisplayName("save should persist and return domain object with generated id")
    void save_shouldPersistAndReturnDomainWithId() {
        // Given
        var todo = new Todo("Buy milk", "Lactose-free");

        // When
        var result = sut.save(todo);

        // Then
        assertThat(result.getId()).isNotNull();
        assertThat(result.getTitle()).isEqualTo("Buy milk");
        assertThat(repository.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("findById should return domain object when entity exists")
    void findById_shouldReturnDomain_whenExists() {
        // Given
        var saved = repository.save(buildEntity("Buy milk", false));

        // When
        var result = sut.findById(saved.getId());

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getTitle()).isEqualTo("Buy milk");
    }

    @Test
    @DisplayName("findById should return empty when entity does not exist")
    void findById_shouldReturnEmpty_whenNotFound() {
        // When
        var result = sut.findById(999L);

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("findAll should return all todos without filter")
    void findAll_shouldReturnAllTodos_withoutFilter() {
        // Given
        repository.save(buildEntity("Task 1", false));
        repository.save(buildEntity("Task 2", true));

        // When
        var result = sut.findAll(PageRequest.of(0, 10), null);

        // Then
        assertThat(result.getTotalElements()).isEqualTo(2);
    }

    @Test
    @DisplayName("findAll should return only completed todos when filter is true")
    void findAll_shouldReturnOnlyCompleted_whenFilterIsTrue() {
        // Given
        repository.save(buildEntity("Pending task", false));
        repository.save(buildEntity("Done task", true));

        // When
        var result = sut.findAll(PageRequest.of(0, 10), true);

        // Then
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).isCompleted()).isTrue();
    }

    @Test
    @DisplayName("findAll should return only pending todos when filter is false")
    void findAll_shouldReturnOnlyPending_whenFilterIsFalse() {
        // Given
        repository.save(buildEntity("Pending task", false));
        repository.save(buildEntity("Done task", true));

        // When
        var result = sut.findAll(PageRequest.of(0, 10), false);

        // Then
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).isCompleted()).isFalse();
    }

    @Test
    @DisplayName("deleteById should remove entity when it exists")
    void deleteById_shouldRemoveEntity_whenExists() {
        // Given
        var saved = repository.save(buildEntity("Buy milk", false));

        // When
        sut.deleteById(saved.getId());

        // Then
        assertThat(repository.findById(saved.getId())).isEmpty();
    }

    @Test
    @DisplayName("deleteById should throw TodoNotFoundException when entity does not exist")
    void deleteById_shouldThrow_whenNotFound() {
        // When & Then
        assertThatThrownBy(() -> sut.deleteById(999L))
                .isInstanceOf(TodoNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    @DisplayName("existsById should return true when entity exists")
    void existsById_shouldReturnTrue_whenExists() {
        // Given
        var saved = repository.save(buildEntity("Buy milk", false));

        // When & Then
        assertThat(sut.existsById(saved.getId())).isTrue();
    }

    @Test
    @DisplayName("existsById should return false when entity does not exist")
    void existsById_shouldReturnFalse_whenNotFound() {
        // When & Then
        assertThat(sut.existsById(999L)).isFalse();
    }
}
