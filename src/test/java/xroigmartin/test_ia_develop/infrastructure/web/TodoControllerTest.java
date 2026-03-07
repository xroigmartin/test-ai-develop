package xroigmartin.test_ia_develop.infrastructure.web;

import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import xroigmartin.test_ia_develop.application.exception.UseCaseExecutionException;
import xroigmartin.test_ia_develop.domain.exception.InvalidTodoIdException;
import xroigmartin.test_ia_develop.domain.exception.TodoNotFoundException;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.domain.model.TodoTitle;
import xroigmartin.test_ia_develop.domain.port.in.CompleteTodoUseCase;
import xroigmartin.test_ia_develop.domain.port.in.CreateTodoUseCase;
import xroigmartin.test_ia_develop.domain.port.in.DeleteTodoUseCase;
import xroigmartin.test_ia_develop.domain.port.in.GetTodoByIdUseCase;
import xroigmartin.test_ia_develop.domain.port.in.ListTodosUseCase;
import xroigmartin.test_ia_develop.domain.port.in.UpdateTodoUseCase;
import xroigmartin.test_ia_develop.infrastructure.web.mapper.TodoWebMapper;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(TodoController.class)
class TodoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CreateTodoUseCase createTodoUseCase;

    @MockitoBean
    private GetTodoByIdUseCase getTodoByIdUseCase;

    @MockitoBean
    private ListTodosUseCase listTodosUseCase;

    @MockitoBean
    private UpdateTodoUseCase updateTodoUseCase;

    @MockitoBean
    private CompleteTodoUseCase completeTodoUseCase;

    @MockitoBean
    private DeleteTodoUseCase deleteTodoUseCase;

    @MockitoBean
    private TodoWebMapper todoWebMapper;

    @Test
    void should_return_201_when_todo_created() throws Exception {
        var id = UUID.randomUUID();
        var todo = Todo.create(new TodoId(id), new TodoTitle("Aprender hexagonal"), "Practicar");
        when(createTodoUseCase.execute(any())).thenReturn(todo);
        when(todoWebMapper.toResponse(todo)).thenReturn(
                new xroigmartin.test_ia_develop.infrastructure.web.dto.TodoResponse(
                        id.toString(), "Aprender hexagonal", "Practicar", false, todo.getCreatedAt(), todo.getUpdatedAt()));

        mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new xroigmartin.test_ia_develop.infrastructure.web.dto.CreateTodoRequest(
                                        "Aprender hexagonal", "Practicar"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Aprender hexagonal"))
                .andExpect(jsonPath("$.completed").value(false));
    }

    @Test
    void should_return_200_with_list_of_todos() throws Exception {
        var todo = Todo.create(TodoId.generate(), new TodoTitle("Tarea 1"), null);
        when(listTodosUseCase.execute()).thenReturn(List.of(todo));
        when(todoWebMapper.toResponse(todo)).thenReturn(
                new xroigmartin.test_ia_develop.infrastructure.web.dto.TodoResponse(
                        todo.getId().toString(), "Tarea 1", null, false, todo.getCreatedAt(), todo.getUpdatedAt()));

        mockMvc.perform(get("/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Tarea 1"));
    }

    @Test
    void should_return_404_when_todo_not_found() throws Exception {
        var id = UUID.randomUUID().toString();
        when(getTodoByIdUseCase.execute(id)).thenThrow(new TodoNotFoundException(id));

        mockMvc.perform(get("/todos/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Todo Not Found"));
    }

    @Test
    void should_return_204_when_todo_deleted() throws Exception {
        var id = UUID.randomUUID().toString();

        mockMvc.perform(delete("/todos/{id}", id))
                .andExpect(status().isNoContent());

        verify(deleteTodoUseCase).execute(id);
    }

    @Test
    void should_return_409_when_todo_already_completed() throws Exception {
        var id = UUID.randomUUID().toString();
        when(completeTodoUseCase.execute(id))
                .thenThrow(new xroigmartin.test_ia_develop.domain.exception.TodoAlreadyCompletedException(id));

        mockMvc.perform(patch("/todos/{id}/complete", id))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Todo Already Completed"));
    }

    @Test
    void should_return_400_when_title_is_blank_on_create() throws Exception {
        mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "", "description": "Descripción válida"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Error"))
                .andExpect(jsonPath("$.errors[0].field").value("title"));
    }

    @Test
    void should_return_400_when_title_is_null_on_create() throws Exception {
        mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description": "Descripción válida"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Error"));
    }

    @Test
    void should_return_400_when_title_exceeds_100_chars_on_create() throws Exception {
        var longTitle = "a".repeat(101);
        mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new xroigmartin.test_ia_develop.infrastructure.web.dto.CreateTodoRequest(longTitle, null))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Error"))
                .andExpect(jsonPath("$.errors[0].field").value("title"));
    }

    @Test
    void should_return_400_when_description_exceeds_500_chars_on_create() throws Exception {
        var longDesc = "a".repeat(501);
        mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new xroigmartin.test_ia_develop.infrastructure.web.dto.CreateTodoRequest("Título válido", longDesc))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Error"))
                .andExpect(jsonPath("$.errors[0].field").value("description"));
    }

    @Test
    void should_return_400_when_id_is_not_a_valid_uuid() throws Exception {
        when(getTodoByIdUseCase.execute("not-a-uuid"))
                .thenThrow(new InvalidTodoIdException("not-a-uuid"));

        mockMvc.perform(get("/todos/not-a-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("INVALID_TODO_ID"));
    }

    @Test
    void should_return_500_with_error_code_when_use_case_execution_fails() throws Exception {
        var id = UUID.randomUUID().toString();
        when(getTodoByIdUseCase.execute(id))
                .thenThrow(new UseCaseExecutionException("DB connection lost", new RuntimeException("timeout")));

        mockMvc.perform(get("/todos/{id}", id))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.title").value("Internal Server Error"))
                .andExpect(jsonPath("$.errorCode").value("USE_CASE_ERROR"));
    }

    @Test
    void should_return_400_when_title_is_blank_on_update() throws Exception {
        var id = UUID.randomUUID().toString();
        mockMvc.perform(put("/todos/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "  ", "description": "Descripción"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Error"));
    }
}
