package xroigmartin.test_ia_develop.bdd.steps;

import tools.jackson.databind.ObjectMapper;
import io.cucumber.java.Before;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import io.cucumber.java.es.Y;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.domain.model.TodoTitle;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepositoryPort;
import xroigmartin.test_ia_develop.infrastructure.web.dto.CreateTodoRequest;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

public class TodoApiSteps {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TodoRepositoryPort todoRepositoryPort;

    private MvcResult lastResult;
    private UUID lastCreatedId;

    @Before
    public void setUp() {
        lastResult = null;
        lastCreatedId = null;
    }

    @Cuando("creo una tarea via API con título {string} y descripción {string}")
    public void creo_una_tarea_via_api(String titulo, String descripcion) throws Exception {
        var request = new CreateTodoRequest(titulo, descripcion);
        lastResult = mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andReturn();

        if (lastResult.getResponse().getStatus() == 201) {
            var body = objectMapper.readTree(lastResult.getResponse().getContentAsString());
            lastCreatedId = UUID.fromString(body.get("id").textValue());
        }
    }

    @Dado("existe una tarea registrada con título {string}")
    public void existe_una_tarea_registrada(String titulo) {
        var todo = Todo.create(TodoId.generate(), new TodoTitle(titulo), null);
        var saved = todoRepositoryPort.save(todo);
        lastCreatedId = saved.id().value();
    }

    @Cuando("solicito la lista de tareas")
    public void solicito_la_lista_de_tareas() throws Exception {
        lastResult = mockMvc.perform(get("/todos")).andReturn();
    }

    @Cuando("solicito la tarea por su identificador")
    public void solicito_la_tarea_por_su_id() throws Exception {
        lastResult = mockMvc.perform(get("/todos/{id}", lastCreatedId)).andReturn();
    }

    @Cuando("solicito una tarea con id aleatorio")
    public void solicito_una_tarea_con_id_aleatorio() throws Exception {
        lastResult = mockMvc.perform(get("/todos/{id}", UUID.randomUUID())).andReturn();
    }

    @Cuando("completo la tarea vía PATCH")
    public void completo_la_tarea_via_patch() throws Exception {
        lastResult = mockMvc.perform(patch("/todos/{id}/complete", lastCreatedId)).andReturn();
    }

    @Cuando("elimino la tarea vía DELETE")
    public void elimino_la_tarea_via_delete() throws Exception {
        lastResult = mockMvc.perform(delete("/todos/{id}", lastCreatedId)).andReturn();
    }

    @Entonces("recibo el código de respuesta {int}")
    public void recibo_el_codigo_de_respuesta(int status) {
        assertThat(lastResult.getResponse().getStatus()).isEqualTo(status);
    }

    @Y("la respuesta contiene el título {string}")
    public void la_respuesta_contiene_el_titulo(String titulo) throws Exception {
        var body = objectMapper.readTree(lastResult.getResponse().getContentAsString());
        assertThat(body.get("title").textValue()).isEqualTo(titulo);
    }

    @Y("la respuesta indica que la tarea está pendiente")
    public void la_respuesta_indica_que_la_tarea_esta_pendiente() throws Exception {
        var body = objectMapper.readTree(lastResult.getResponse().getContentAsString());
        assertThat(body.get("completed").booleanValue()).isFalse();
    }

    @Y("la respuesta indica que la tarea está completada")
    public void la_respuesta_indica_que_la_tarea_esta_completada() throws Exception {
        var body = objectMapper.readTree(lastResult.getResponse().getContentAsString());
        assertThat(body.get("completed").booleanValue()).isTrue();
    }

    @Y("la respuesta es un array JSON")
    public void la_respuesta_es_un_array_json() throws Exception {
        var body = objectMapper.readTree(lastResult.getResponse().getContentAsString());
        assertThat(body.isArray()).isTrue();
    }

    @Cuando("intento crear una tarea con título vacío")
    public void intento_crear_una_tarea_con_titulo_vacio() throws Exception {
        var request = new CreateTodoRequest("", null);
        lastResult = mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andReturn();
    }

    @Cuando("intento crear una tarea con título de 101 caracteres")
    public void intento_crear_una_tarea_con_titulo_demasiado_largo() throws Exception {
        var request = new CreateTodoRequest("a".repeat(101), null);
        lastResult = mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andReturn();
    }

    @Cuando("intento crear una tarea con descripción de 501 caracteres")
    public void intento_crear_una_tarea_con_descripcion_demasiado_larga() throws Exception {
        var request = new CreateTodoRequest("Título válido", "d".repeat(501));
        lastResult = mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andReturn();
    }

    @Y("la respuesta contiene errores de validación")
    public void la_respuesta_contiene_errores_de_validacion() throws Exception {
        var body = objectMapper.readTree(lastResult.getResponse().getContentAsString());
        assertThat(body.get("title").textValue()).isEqualTo("Error de validación");
        assertThat(body.get("errors").isArray()).isTrue();
        assertThat(body.get("errors").size()).isGreaterThan(0);
    }
}
