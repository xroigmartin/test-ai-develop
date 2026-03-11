package xroigmartin.test_ia_develop.infrastructure.web.controller;

import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import xroigmartin.test_ia_develop.domain.exception.TodoAlreadyCompletedException;
import xroigmartin.test_ia_develop.domain.exception.TodoNotFoundException;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.domain.model.TodoTitle;
import xroigmartin.test_ia_develop.infrastructure.web.dto.CreateTodoRequest;
import xroigmartin.test_ia_develop.infrastructure.web.dto.UpdateTodoRequest;
import xroigmartin.test_ia_develop.domain.port.in.*;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TodoController.class)
class TodoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private GetAllTodosUseCase getAllTodosUseCase;

    @MockitoBean
    private GetTodoByIdUseCase getTodoByIdUseCase;

    @MockitoBean
    private CreateTodoUseCase createTodoUseCase;

    @MockitoBean
    private UpdateTodoUseCase updateTodoUseCase;

    @MockitoBean
    private CompleteTodoUseCase completeTodoUseCase;

    @MockitoBean
    private DeleteTodoUseCase deleteTodoUseCase;

    @Test
    void should_get_all_todos() throws Exception {
        var todo = Todo.create(TodoId.newId(), TodoTitle.of("Task"), "Desc");
        when(getAllTodosUseCase.execute()).thenReturn(List.of(todo));

        mockMvc.perform(get("/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Task"))
                .andExpect(jsonPath("$[0].description").value("Desc"))
                .andExpect(jsonPath("$[0].completed").value(false));
    }

    @Test
    void should_get_todo_by_id() throws Exception {
        var id = TodoId.newId();
        var todo = Todo.create(id, TodoTitle.of("Task"), null);
        when(getTodoByIdUseCase.execute(any())).thenReturn(todo);

        mockMvc.perform(get("/todos/" + id.value()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.value()))
                .andExpect(jsonPath("$.title").value("Task"));
    }

    @Test
    void should_return_404_when_todo_not_found() throws Exception {
        var id = TodoId.newId();
        when(getTodoByIdUseCase.execute(any())).thenThrow(new TodoNotFoundException(id));

        mockMvc.perform(get("/todos/" + id.value()))
                .andExpect(status().isNotFound());
    }

    @Test
    void should_create_todo_and_return_201() throws Exception {
        var todo = Todo.create(TodoId.newId(), TodoTitle.of("New task"), "Desc");
        when(createTodoUseCase.execute(any())).thenReturn(todo);
        var request = new CreateTodoRequest("New task", "Desc");

        mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("New task"));
    }

    @Test
    void should_update_todo() throws Exception {
        var id = TodoId.newId();
        var todo = Todo.create(id, TodoTitle.of("Updated task"), "New desc");
        when(updateTodoUseCase.execute(any())).thenReturn(todo);
        var request = new UpdateTodoRequest("Updated task", "New desc");

        mockMvc.perform(put("/todos/" + id.value())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated task"));
    }

    @Test
    void should_complete_todo() throws Exception {
        var id = TodoId.newId();
        var todo = Todo.create(id, TodoTitle.of("Task"), null);
        todo.complete();
        when(completeTodoUseCase.execute(any())).thenReturn(todo);

        mockMvc.perform(patch("/todos/" + id.value() + "/complete"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completed").value(true));
    }

    @Test
    void should_return_409_when_todo_already_completed() throws Exception {
        var id = TodoId.newId();
        when(completeTodoUseCase.execute(any())).thenThrow(new TodoAlreadyCompletedException(id));

        mockMvc.perform(patch("/todos/" + id.value() + "/complete"))
                .andExpect(status().isConflict());
    }

    @Test
    void should_delete_todo_and_return_204() throws Exception {
        var id = TodoId.newId();

        mockMvc.perform(delete("/todos/" + id.value()))
                .andExpect(status().isNoContent());

        verify(deleteTodoUseCase).execute(any());
    }

    @Test
    void should_return_404_when_deleting_nonexistent_todo() throws Exception {
        var id = TodoId.newId();
        doThrow(new TodoNotFoundException(id)).when(deleteTodoUseCase).execute(any());

        mockMvc.perform(delete("/todos/" + id.value()))
                .andExpect(status().isNotFound());
    }

    @Test
    void should_return_400_when_creating_todo_with_blank_title() throws Exception {
        var request = new CreateTodoRequest("", "Desc");

        mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"));
    }

    @Test
    void should_return_400_when_creating_todo_with_null_title() throws Exception {
        mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":null,\"description\":\"Desc\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"));
    }

    @Test
    void should_return_400_when_creating_todo_with_title_too_long() throws Exception {
        var longTitle = "A".repeat(101);
        var request = new CreateTodoRequest(longTitle, "Desc");

        mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"));
    }

    @Test
    void should_return_400_when_creating_todo_with_description_too_long() throws Exception {
        var longDescription = "A".repeat(501);
        var request = new CreateTodoRequest("Valid title", longDescription);

        mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"));
    }

    @Test
    void should_return_400_when_updating_todo_with_blank_title() throws Exception {
        var id = TodoId.newId();
        var request = new UpdateTodoRequest("", "Desc");

        mockMvc.perform(put("/todos/" + id.value())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"));
    }

    @Test
    void should_return_400_when_updating_todo_with_title_too_long() throws Exception {
        var id = TodoId.newId();
        var longTitle = "A".repeat(101);
        var request = new UpdateTodoRequest(longTitle, "Desc");

        mockMvc.perform(put("/todos/" + id.value())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"));
    }
}
