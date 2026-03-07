package xroigmartin.test_ia_develop.infrastructure.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import tools.jackson.databind.ObjectMapper;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import xroigmartin.test_ia_develop.config.TestcontainersConfiguration;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.domain.model.TodoTitle;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepositoryPort;
import xroigmartin.test_ia_develop.infrastructure.web.dto.CreateTodoRequest;
import xroigmartin.test_ia_develop.infrastructure.web.dto.UpdateTodoRequest;

import java.util.UUID;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class TodoControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TodoRepositoryPort todoRepositoryPort;

    @Test
    void should_return_201_and_todo_when_post_with_valid_body() throws Exception {
        var request = new CreateTodoRequest("Tarea POST", "Descripción de prueba");

        mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title", is("Tarea POST")))
                .andExpect(jsonPath("$.completed", is(false)))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.createdAt").exists());
    }

    @Test
    void should_return_400_with_problem_detail_when_post_title_is_blank() throws Exception {
        var request = new CreateTodoRequest("", null);

        mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title", is("Error de validación")))
                .andExpect(jsonPath("$.detail", is("Datos de entrada inválidos")))
                .andExpect(jsonPath("$.errors").isArray())
                .andExpect(jsonPath("$.errors[0]").value(org.hamcrest.Matchers.containsString("title")));
    }

    @Test
    void should_return_400_when_post_title_is_null() throws Exception {
        mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"sin título\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title", is("Error de validación")))
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    void should_return_400_when_post_title_exceeds_100_chars() throws Exception {
        var longTitle = "a".repeat(101);
        var request = new CreateTodoRequest(longTitle, null);

        mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title", is("Error de validación")))
                .andExpect(jsonPath("$.errors[0]").value(org.hamcrest.Matchers.containsString("100")));
    }

    @Test
    void should_return_400_when_post_description_exceeds_500_chars() throws Exception {
        var longDesc = "d".repeat(501);
        var request = new CreateTodoRequest("Título válido", longDesc);

        mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title", is("Error de validación")))
                .andExpect(jsonPath("$.errors[0]").value(org.hamcrest.Matchers.containsString("500")));
    }

    @Test
    void should_return_400_when_put_title_is_blank() throws Exception {
        var id = TodoId.generate();
        todoRepositoryPort.save(Todo.create(id, new TodoTitle("Original"), null));
        var request = new UpdateTodoRequest("", null);

        mockMvc.perform(put("/todos/{id}", id.value())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title", is("Error de validación")))
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    void should_return_400_when_put_title_exceeds_100_chars() throws Exception {
        var id = TodoId.generate();
        todoRepositoryPort.save(Todo.create(id, new TodoTitle("Original"), null));
        var request = new UpdateTodoRequest("a".repeat(101), null);

        mockMvc.perform(put("/todos/{id}", id.value())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title", is("Error de validación")));
    }

    @Test
    void should_return_200_with_list_when_get_all() throws Exception {
        todoRepositoryPort.save(Todo.create(TodoId.generate(), new TodoTitle("Lista GET"), null));

        mockMvc.perform(get("/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void should_return_200_with_todo_when_get_by_existing_id() throws Exception {
        var id = TodoId.generate();
        todoRepositoryPort.save(Todo.create(id, new TodoTitle("GET por id"), null));

        mockMvc.perform(get("/todos/{id}", id.value()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("GET por id")));
    }

    @Test
    void should_return_404_when_get_by_nonexistent_id() throws Exception {
        mockMvc.perform(get("/todos/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    @Test
    void should_return_200_with_updated_todo_when_put() throws Exception {
        var id = TodoId.generate();
        todoRepositoryPort.save(Todo.create(id, new TodoTitle("Original"), "Desc original"));
        var request = new UpdateTodoRequest("Actualizada", "Nueva desc");

        mockMvc.perform(put("/todos/{id}", id.value())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Actualizada")))
                .andExpect(jsonPath("$.description", is("Nueva desc")));
    }

    @Test
    void should_return_404_when_put_nonexistent_todo() throws Exception {
        var request = new UpdateTodoRequest("Título", null);

        mockMvc.perform(put("/todos/{id}", UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void should_return_200_with_completed_todo_when_patch_complete() throws Exception {
        var id = TodoId.generate();
        todoRepositoryPort.save(Todo.create(id, new TodoTitle("Completar PATCH"), null));

        mockMvc.perform(patch("/todos/{id}/complete", id.value()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completed", is(true)));
    }

    @Test
    void should_return_204_when_delete_existing_todo() throws Exception {
        var id = TodoId.generate();
        todoRepositoryPort.save(Todo.create(id, new TodoTitle("Eliminar DELETE"), null));

        mockMvc.perform(delete("/todos/{id}", id.value()))
                .andExpect(status().isNoContent());
    }

    @Test
    void should_return_404_when_delete_nonexistent_todo() throws Exception {
        mockMvc.perform(delete("/todos/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }
}
