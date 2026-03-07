package xroigmartin.test_ia_develop.infrastructure.persistence;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import xroigmartin.test_ia_develop.config.TestcontainersConfiguration;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.domain.model.TodoTitle;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepositoryPort;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class TodoRepositoryAdapterIT {

    @Autowired
    TodoRepositoryPort todoRepositoryPort;

    @Test
    void should_save_and_find_todo_by_id() {
        var id = TodoId.generate();
        var title = new TodoTitle("Test integración");
        var todo = Todo.create(id, title, "Descripción de prueba");

        todoRepositoryPort.save(todo);
        var found = todoRepositoryPort.findById(id);

        assertThat(found).isPresent();
        assertThat(found.get().title().value()).isEqualTo("Test integración");
        assertThat(found.get().isCompleted()).isFalse();
        assertThat(found.get().createdAt()).isNotNull();
    }

    @Test
    void should_persist_completed_state_when_todo_is_saved_as_completed() {
        var todo = Todo.create(TodoId.generate(), new TodoTitle("Completar"), null);
        var completed = todo.complete();

        var saved = todoRepositoryPort.save(completed);

        assertThat(saved.isCompleted()).isTrue();
    }

    @Test
    void should_return_empty_when_todo_does_not_exist() {
        var missing = todoRepositoryPort.findById(TodoId.generate());

        assertThat(missing).isEmpty();
    }

    @Test
    void should_return_all_todos() {
        todoRepositoryPort.save(Todo.create(TodoId.generate(), new TodoTitle("Tarea A"), null));
        todoRepositoryPort.save(Todo.create(TodoId.generate(), new TodoTitle("Tarea B"), null));

        var all = todoRepositoryPort.findAll();

        assertThat(all).hasSizeGreaterThanOrEqualTo(2);
    }
}
