package xroigmartin.test_ia_develop.infrastructure.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.infrastructure.persistence.entity.TodoEntity;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@DataJpaTest
@Import(TodoRepositoryAdapter.class)
@DisplayName("TodoRepositoryAdapter tests")
class TodoRepositoryAdapterTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void configureDataSource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
    }

    @Autowired
    private TodoRepositoryAdapter sut;

    @Autowired
    private TodoJpaRepository jpaRepository;

    @BeforeEach
    void setUp() {
        jpaRepository.deleteAll();
    }

    @Test
    @DisplayName("save should persist and return domain object with generated id")
    void save_shouldPersistAndReturnDomainWithId() {
        // Given
        var todo = new Todo("Comprar leche", "Sin lactosa");

        // When
        var result = sut.save(todo);

        // Then
        assertThat(result.getId()).isNotNull();
        assertThat(result.getTitle()).isEqualTo("Comprar leche");
        assertThat(result.getDescription()).isEqualTo("Sin lactosa");
        assertThat(result.isCompleted()).isFalse();
        assertThat(jpaRepository.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("findById should return domain object when entity exists")
    void findById_shouldReturnDomain_whenExists() {
        // Given
        var saved = jpaRepository.save(buildEntity("Tarea existente", false));

        // When
        var result = sut.findById(saved.getId());

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getTitle()).isEqualTo("Tarea existente");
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
    @DisplayName("findAll should return all todos when completed filter is null")
    void findAll_shouldReturnAllTodos_whenCompletedFilterIsNull() {
        // Given
        jpaRepository.save(buildEntity("Pendiente", false));
        jpaRepository.save(buildEntity("Completada", true));
        var pageable = PageRequest.of(0, 10);

        // When
        var result = sut.findAll(pageable, null);

        // Then
        assertThat(result.getTotalElements()).isEqualTo(2);
    }

    @Test
    @DisplayName("findAll should return only completed todos when filter is true")
    void findAll_shouldReturnOnlyCompleted_whenFilterIsTrue() {
        // Given
        jpaRepository.save(buildEntity("Pendiente", false));
        jpaRepository.save(buildEntity("Completada", true));
        var pageable = PageRequest.of(0, 10);

        // When
        var result = sut.findAll(pageable, true);

        // Then
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().getFirst().getTitle()).isEqualTo("Completada");
    }

    @Test
    @DisplayName("findAll should return only pending todos when filter is false")
    void findAll_shouldReturnOnlyPending_whenFilterIsFalse() {
        // Given
        jpaRepository.save(buildEntity("Pendiente", false));
        jpaRepository.save(buildEntity("Completada", true));
        var pageable = PageRequest.of(0, 10);

        // When
        var result = sut.findAll(pageable, false);

        // Then
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().getFirst().isCompleted()).isFalse();
    }

    @Test
    @DisplayName("deleteById should remove entity when it exists")
    void deleteById_shouldRemoveEntity_whenExists() {
        // Given
        var saved = jpaRepository.save(buildEntity("A eliminar", false));

        // When
        sut.deleteById(saved.getId());

        // Then
        assertThat(jpaRepository.findById(saved.getId())).isEmpty();
    }

    private TodoEntity buildEntity(String title, boolean completed) {
        var entity = new TodoEntity();
        entity.setTitle(title);
        entity.setCompleted(completed);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setUpdatedAt(LocalDateTime.now());
        return entity;
    }
}
