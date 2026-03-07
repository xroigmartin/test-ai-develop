package xroigmartin.test_ia_develop.infrastructure.persistence;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import xroigmartin.test_ia_develop.infrastructure.persistence.entity.TodoJpaEntity;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class TodoJpaRepositoryTest {

    @Autowired
    private TodoJpaRepository todoJpaRepository;

    @Test
    void should_save_and_find_todo_by_id() {
        var entity = TodoJpaEntity.builder()
                .id(UUID.randomUUID())
                .title("Aprender hexagonal")
                .description("Practicar arquitectura")
                .completed(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        var saved = todoJpaRepository.save(entity);
        var found = todoJpaRepository.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getTitle()).isEqualTo("Aprender hexagonal");
        assertThat(found.get().getDescription()).isEqualTo("Practicar arquitectura");
        assertThat(found.get().isCompleted()).isFalse();
        assertThat(found.get().getCreatedAt()).isNotNull();
        assertThat(found.get().getUpdatedAt()).isNotNull();
    }

    @Test
    void should_persist_todo_without_description() {
        var entity = TodoJpaEntity.builder()
                .id(UUID.randomUUID())
                .title("Tarea sin descripción")
                .completed(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        var saved = todoJpaRepository.save(entity);
        var found = todoJpaRepository.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getDescription()).isNull();
    }

    @Test
    void should_update_completed_status() {
        var entity = TodoJpaEntity.builder()
                .id(UUID.randomUUID())
                .title("Tarea pendiente")
                .completed(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        var saved = todoJpaRepository.save(entity);
        saved.setCompleted(true);
        saved.setUpdatedAt(LocalDateTime.now());
        todoJpaRepository.save(saved);

        var found = todoJpaRepository.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().isCompleted()).isTrue();
    }

    @Test
    void should_delete_todo_by_id() {
        var entity = TodoJpaEntity.builder()
                .id(UUID.randomUUID())
                .title("Tarea a eliminar")
                .completed(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        var saved = todoJpaRepository.save(entity);
        todoJpaRepository.deleteById(saved.getId());

        assertThat(todoJpaRepository.findById(saved.getId())).isEmpty();
    }
}
