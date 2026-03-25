package xroigmartin.test_ia_develop.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.PageRequest;
import xroigmartin.test_ia_develop.entity.Todo;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class TodoRepositoryTest {

    @Autowired
    private TodoRepository todoRepository;

    @Test
    void should_save_todo_and_generate_id() {
        var todo = Todo.builder()
                .title("Tarea de prueba")
                .description("Descripción de la tarea")
                .build();

        var saved = todoRepository.save(todo);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getTitle()).isEqualTo("Tarea de prueba");
        assertThat(saved.getDescription()).isEqualTo("Descripción de la tarea");
    }

    @Test
    void should_default_completed_to_false() {
        var todo = Todo.builder().title("Nueva tarea").build();

        var saved = todoRepository.save(todo);

        assertThat(saved.isCompleted()).isFalse();
    }

    @Test
    void should_set_audit_dates_on_save() {
        var todo = Todo.builder().title("Tarea con auditoría").build();

        var saved = todoRepository.save(todo);

        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();
    }

    @Test
    void should_find_todo_by_id() {
        var todo = Todo.builder().title("Búscame").build();
        var saved = todoRepository.save(todo);

        var found = todoRepository.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getTitle()).isEqualTo("Búscame");
    }

    @Test
    void should_find_todos_by_completed_status() {
        todoRepository.save(Todo.builder().title("Pendiente 1").build());
        todoRepository.save(Todo.builder().title("Pendiente 2").build());
        todoRepository.save(Todo.builder().title("Completada").completed(true).build());

        var pending = todoRepository.findByCompleted(false);
        var completed = todoRepository.findByCompleted(true);

        assertThat(pending).hasSize(2);
        assertThat(completed).hasSize(1);
    }

    @Test
    void should_find_todos_by_completed_status_with_pagination() {
        todoRepository.save(Todo.builder().title("P1").build());
        todoRepository.save(Todo.builder().title("P2").build());
        todoRepository.save(Todo.builder().title("P3").build());
        todoRepository.save(Todo.builder().title("C1").completed(true).build());

        var pendingPage = todoRepository.findByCompleted(false, PageRequest.of(0, 2));
        var completedPage = todoRepository.findByCompleted(true, PageRequest.of(0, 10));

        assertThat(pendingPage.getTotalElements()).isEqualTo(3);
        assertThat(pendingPage.getContent()).hasSize(2);
        assertThat(completedPage.getTotalElements()).isEqualTo(1);
    }

    @Test
    void should_find_all_todos_with_pagination() {
        todoRepository.save(Todo.builder().title("A").build());
        todoRepository.save(Todo.builder().title("B").build());
        todoRepository.save(Todo.builder().title("C").build());

        var page = todoRepository.findAll(PageRequest.of(0, 2));

        assertThat(page.getTotalElements()).isEqualTo(3);
        assertThat(page.getContent()).hasSize(2);
    }

    @Test
    void should_delete_todo() {
        var todo = Todo.builder().title("Eliminarme").build();
        var saved = todoRepository.save(todo);

        todoRepository.deleteById(saved.getId());

        assertThat(todoRepository.findById(saved.getId())).isEmpty();
    }
}
