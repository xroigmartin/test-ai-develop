package xroigmartin.test_ia_develop.bdd.steps;

import io.cucumber.java.Before;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import io.cucumber.java.es.Y;
import org.springframework.beans.factory.annotation.Autowired;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.domain.model.TodoTitle;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepositoryPort;

import static org.assertj.core.api.Assertions.assertThat;

public class TodoManagementSteps {

    @Autowired
    private TodoRepositoryPort todoRepositoryPort;

    private Todo savedTodo;

    @Before
    public void setUp() {
        savedTodo = null;
    }

    @Dado("el sistema está disponible")
    public void el_sistema_esta_disponible() {
        // El contexto Spring está activo
    }

    @Cuando("creo una tarea con título {string} y descripción {string}")
    public void creo_una_tarea_con_titulo_y_descripcion(String titulo, String descripcion) {
        var todo = Todo.create(TodoId.generate(), new TodoTitle(titulo), descripcion);
        savedTodo = todoRepositoryPort.save(todo);
    }

    @Entonces("la tarea se persiste con estado pendiente")
    public void la_tarea_se_persiste_con_estado_pendiente() {
        assertThat(savedTodo.isCompleted()).isFalse();
        var found = todoRepositoryPort.findById(savedTodo.id());
        assertThat(found).isPresent();
        assertThat(found.get().isCompleted()).isFalse();
    }

    @Y("la tarea tiene fecha de creación")
    public void la_tarea_tiene_fecha_de_creacion() {
        assertThat(savedTodo.createdAt()).isNotNull();
    }

    @Dado("existe una tarea con título {string}")
    public void existe_una_tarea_con_titulo(String titulo) {
        var todo = Todo.create(TodoId.generate(), new TodoTitle(titulo), null);
        savedTodo = todoRepositoryPort.save(todo);
    }

    @Cuando("completo la tarea")
    public void completo_la_tarea() {
        var completed = savedTodo.complete();
        savedTodo = todoRepositoryPort.save(completed);
    }

    @Entonces("la tarea queda marcada como completada")
    public void la_tarea_queda_marcada_como_completada() {
        assertThat(savedTodo.isCompleted()).isTrue();
        var found = todoRepositoryPort.findById(savedTodo.id());
        assertThat(found).isPresent();
        assertThat(found.get().isCompleted()).isTrue();
    }
}
