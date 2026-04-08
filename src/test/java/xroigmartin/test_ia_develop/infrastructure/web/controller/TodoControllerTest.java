package xroigmartin.test_ia_develop.infrastructure.web.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import xroigmartin.test_ia_develop.domain.exception.TodoNotFoundException;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.domain.port.in.*;
import xroigmartin.test_ia_develop.infrastructure.web.dto.CreateTodoRequest;
import xroigmartin.test_ia_develop.infrastructure.web.dto.UpdateTodoRequest;
import xroigmartin.test_ia_develop.infrastructure.web.mapper.TodoWebMapper;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TodoController.class)
@Import(TodoWebMapper.class)
class TodoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private CreateTodoUseCase createTodoUseCase;

    @MockitoBean
    private GetTodoByIdUseCase getTodoByIdUseCase;

    @MockitoBean
    private GetAllTodosUseCase getAllTodosUseCase;

    @MockitoBean
    private UpdateTodoUseCase updateTodoUseCase;

    @MockitoBean
    private CompleteTodoUseCase completeTodoUseCase;

    @MockitoBean
    private DeleteTodoUseCase deleteTodoUseCase;

    @Test
    void shouldCreateTodoAndReturn201() throws Exception {
        Todo created = Todo.create("Comprar leche", "Sin lactosa");
        created.setId(new TodoId(1L));
        when(createTodoUseCase.createTodo("Comprar leche", "Sin lactosa")).thenReturn(created);

        mockMvc.perform(post("/api/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CreateTodoRequest("Comprar leche", "Sin lactosa"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.title").value("Comprar leche"))
                .andExpect(jsonPath("$.completed").value(false));
    }

    @Test
    void shouldReturn400WhenCreatingTodoWithBlankTitle() throws Exception {
        mockMvc.perform(post("/api/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CreateTodoRequest("", "description"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn400WhenCreatingTodoWithNullTitle() throws Exception {
        mockMvc.perform(post("/api/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"without title\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldGetAllTodosPaginated() throws Exception {
        Todo todo = Todo.create("Tarea", null);
        todo.setId(new TodoId(1L));
        when(getAllTodosUseCase.getAllTodos(isNull(), any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(todo)));

        mockMvc.perform(get("/api/todos").param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1L));
    }

    @Test
    void shouldFilterTodosByCompleted() throws Exception {
        Todo todo = Todo.create("Completada", null);
        todo.setId(new TodoId(2L));
        todo.markAsCompleted();
        when(getAllTodosUseCase.getAllTodos(eq(true), any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(todo)));

        mockMvc.perform(get("/api/todos").param("completed", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].completed").value(true));
    }

    @Test
    void shouldGetTodoByIdAndReturn200() throws Exception {
        Todo todo = Todo.create("Tarea", "Descripción");
        todo.setId(new TodoId(1L));
        when(getTodoByIdUseCase.getTodoById(1L)).thenReturn(todo);

        mockMvc.perform(get("/api/todos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.title").value("Tarea"));
    }

    @Test
    void shouldReturn404WhenTodoNotFound() throws Exception {
        when(getTodoByIdUseCase.getTodoById(99L)).thenThrow(new TodoNotFoundException(99L));

        mockMvc.perform(get("/api/todos/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldUpdateTodoAndReturn200() throws Exception {
        Todo updated = Todo.create("Comprar pan", "Con semillas");
        updated.setId(new TodoId(1L));
        when(updateTodoUseCase.updateTodo(eq(1L), eq("Comprar pan"), eq("Con semillas")))
                .thenReturn(updated);

        mockMvc.perform(put("/api/todos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new UpdateTodoRequest("Comprar pan", "Con semillas"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Comprar pan"));
    }

    @Test
    void shouldReturn404WhenUpdatingNonExistentTodo() throws Exception {
        when(updateTodoUseCase.updateTodo(eq(99L), anyString(), any()))
                .thenThrow(new TodoNotFoundException(99L));

        mockMvc.perform(put("/api/todos/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new UpdateTodoRequest("Título", null))))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldCompleteTodoAndReturn200() throws Exception {
        Todo completed = Todo.create("Tarea", null);
        completed.setId(new TodoId(1L));
        completed.markAsCompleted();
        when(completeTodoUseCase.completeTodo(1L)).thenReturn(completed);

        mockMvc.perform(patch("/api/todos/1/complete"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completed").value(true));
    }

    @Test
    void shouldDeleteTodoAndReturn204() throws Exception {
        mockMvc.perform(delete("/api/todos/1"))
                .andExpect(status().isNoContent());

        verify(deleteTodoUseCase).deleteTodo(1L);
    }

    @Test
    void shouldReturn404WhenDeletingNonExistentTodo() throws Exception {
        doThrow(new TodoNotFoundException(99L)).when(deleteTodoUseCase).deleteTodo(99L);

        mockMvc.perform(delete("/api/todos/99"))
                .andExpect(status().isNotFound());
    }
}
