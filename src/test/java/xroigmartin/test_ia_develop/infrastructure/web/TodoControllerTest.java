package xroigmartin.test_ia_develop.infrastructure.web;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;
import xroigmartin.test_ia_develop.domain.exception.TodoAlreadyCompletedException;
import xroigmartin.test_ia_develop.domain.exception.TodoNotFoundException;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.port.in.*;
import xroigmartin.test_ia_develop.infrastructure.web.dto.CreateTodoRequest;
import xroigmartin.test_ia_develop.infrastructure.web.dto.UpdateTodoRequest;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TodoController.class)
@DisplayName("TodoController tests")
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

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 4, 7, 10, 0);

    private Todo buildTodo(Long id, String title, boolean completed) {
        return new Todo(id, title, null, completed, NOW, NOW);
    }

    @Nested
    @DisplayName("POST /api/todos")
    class Create {

        @Test
        @DisplayName("should return 201 and created todo when request is valid")
        void shouldReturn201_whenRequestIsValid() throws Exception {
            // Given
            var request = new CreateTodoRequest("Comprar leche", "Sin lactosa");
            var created = new Todo(1L, "Comprar leche", "Sin lactosa", false, NOW, NOW);
            when(createTodoUseCase.create(any(), any())).thenReturn(created);

            // When & Then
            mockMvc.perform(post("/api/todos")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(1L))
                    .andExpect(jsonPath("$.title").value("Comprar leche"))
                    .andExpect(jsonPath("$.completed").value(false));
        }

        @Test
        @DisplayName("should return 400 when title is missing")
        void shouldReturn400_whenTitleIsMissing() throws Exception {
            // When & Then
            mockMvc.perform(post("/api/todos")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"description\":\"Sin lactosa\"}"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("should return 400 when title exceeds 100 characters")
        void shouldReturn400_whenTitleExceeds100Chars() throws Exception {
            // Given
            var longTitle = "a".repeat(101);
            var request = new CreateTodoRequest(longTitle, null);

            // When & Then
            mockMvc.perform(post("/api/todos")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("should return 400 when description exceeds 500 characters")
        void shouldReturn400_whenDescriptionExceeds500Chars() throws Exception {
            // Given
            var longDesc = "a".repeat(501);
            var request = new CreateTodoRequest("Título válido", longDesc);

            // When & Then
            mockMvc.perform(post("/api/todos")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("GET /api/todos")
    class ListAll {

        @Test
        @DisplayName("should return 200 and page of todos")
        void shouldReturn200_withPageOfTodos() throws Exception {
            // Given
            var todos = List.of(buildTodo(1L, "Tarea 1", false));
            var page = new PageImpl<>(todos, PageRequest.of(0, 10), 1);
            when(listTodosUseCase.list(any(), any())).thenReturn(page);

            // When & Then
            mockMvc.perform(get("/api/todos")
                            .param("page", "0")
                            .param("size", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content[0].id").value(1L))
                    .andExpect(jsonPath("$.totalElements").value(1));
        }

        @Test
        @DisplayName("should return 200 with only completed todos when filter is true")
        void shouldReturn200_withFilteredByCompleted() throws Exception {
            // Given
            var todos = List.of(buildTodo(1L, "Tarea completada", true));
            var page = new PageImpl<>(todos, PageRequest.of(0, 10), 1);
            when(listTodosUseCase.list(any(), any())).thenReturn(page);

            // When & Then
            mockMvc.perform(get("/api/todos").param("completed", "true"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content[0].completed").value(true));
        }
    }

    @Nested
    @DisplayName("GET /api/todos/{id}")
    class GetById {

        @Test
        @DisplayName("should return 200 and todo when found")
        void shouldReturn200_whenFound() throws Exception {
            // Given
            var todo = buildTodo(1L, "Comprar leche", false);
            when(getTodoByIdUseCase.getById(1L)).thenReturn(todo);

            // When & Then
            mockMvc.perform(get("/api/todos/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(1L))
                    .andExpect(jsonPath("$.title").value("Comprar leche"));
        }

        @Test
        @DisplayName("should return 404 when not found")
        void shouldReturn404_whenNotFound() throws Exception {
            // Given
            when(getTodoByIdUseCase.getById(anyLong()))
                    .thenThrow(new TodoNotFoundException(99L));

            // When & Then
            mockMvc.perform(get("/api/todos/99"))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("PUT /api/todos/{id}")
    class UpdateTodo {

        @Test
        @DisplayName("should return 200 and updated todo when valid")
        void shouldReturn200_whenValid() throws Exception {
            // Given
            var request = new UpdateTodoRequest("Comprar pan", null);
            var updated = buildTodo(1L, "Comprar pan", false);
            when(updateTodoUseCase.update(any(), any(), any())).thenReturn(updated);

            // When & Then
            mockMvc.perform(put("/api/todos/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.title").value("Comprar pan"));
        }

        @Test
        @DisplayName("should return 404 when todo does not exist")
        void shouldReturn404_whenNotFound() throws Exception {
            // Given
            var request = new UpdateTodoRequest("Título", null);
            when(updateTodoUseCase.update(anyLong(), any(), any()))
                    .thenThrow(new TodoNotFoundException(99L));

            // When & Then
            mockMvc.perform(put("/api/todos/99")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("PATCH /api/todos/{id}/complete")
    class CompleteTodo {

        @Test
        @DisplayName("should return 200 and completed todo when pending")
        void shouldReturn200_whenPending() throws Exception {
            // Given
            var completed = new Todo(1L, "Tarea", null, true, NOW, NOW);
            when(completeTodoUseCase.complete(1L)).thenReturn(completed);

            // When & Then
            mockMvc.perform(patch("/api/todos/1/complete"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.completed").value(true));
        }

        @Test
        @DisplayName("should return 409 when already completed")
        void shouldReturn409_whenAlreadyCompleted() throws Exception {
            // Given
            when(completeTodoUseCase.complete(anyLong()))
                    .thenThrow(new TodoAlreadyCompletedException(1L));

            // When & Then
            mockMvc.perform(patch("/api/todos/1/complete"))
                    .andExpect(status().isConflict());
        }
    }

    @Nested
    @DisplayName("DELETE /api/todos/{id}")
    class DeleteTodo {

        @Test
        @DisplayName("should return 204 when todo exists")
        void shouldReturn204_whenExists() throws Exception {
            // When & Then
            mockMvc.perform(delete("/api/todos/1"))
                    .andExpect(status().isNoContent());
        }

        @Test
        @DisplayName("should return 404 when todo does not exist")
        void shouldReturn404_whenNotFound() throws Exception {
            // Given
            doThrow(new TodoNotFoundException(99L)).when(deleteTodoUseCase).delete(anyLong());

            // When & Then
            mockMvc.perform(delete("/api/todos/99"))
                    .andExpect(status().isNotFound());
        }
    }
}
