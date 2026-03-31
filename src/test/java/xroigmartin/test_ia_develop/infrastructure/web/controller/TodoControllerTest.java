package xroigmartin.test_ia_develop.infrastructure.web.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;
import xroigmartin.test_ia_develop.domain.exception.TodoAlreadyCompletedException;
import xroigmartin.test_ia_develop.domain.exception.TodoNotFoundException;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.port.in.CompleteTodoUseCase;
import xroigmartin.test_ia_develop.domain.port.in.CreateTodoUseCase;
import xroigmartin.test_ia_develop.domain.port.in.DeleteTodoUseCase;
import xroigmartin.test_ia_develop.domain.port.in.GetAllTodosUseCase;
import xroigmartin.test_ia_develop.domain.port.in.GetTodoByIdUseCase;
import xroigmartin.test_ia_develop.domain.port.in.UpdateTodoUseCase;
import xroigmartin.test_ia_develop.infrastructure.web.dto.CreateTodoRequest;
import xroigmartin.test_ia_develop.infrastructure.web.dto.UpdateTodoRequest;
import xroigmartin.test_ia_develop.infrastructure.web.handler.GlobalExceptionHandler;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TodoController.class)
@Import(GlobalExceptionHandler.class)
@DisplayName("TodoController tests")
class TodoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CreateTodoUseCase createTodoUseCase;

    @MockitoBean
    private GetAllTodosUseCase getAllTodosUseCase;

    @MockitoBean
    private GetTodoByIdUseCase getTodoByIdUseCase;

    @MockitoBean
    private UpdateTodoUseCase updateTodoUseCase;

    @MockitoBean
    private CompleteTodoUseCase completeTodoUseCase;

    @MockitoBean
    private DeleteTodoUseCase deleteTodoUseCase;

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 3, 31, 10, 0);

    private Todo buildTodo(Long id, String title, boolean completed) {
        return new Todo(id, title, "description", completed, NOW, NOW);
    }

    @Nested
    @DisplayName("POST /api/todos")
    class Create {

        @Test
        @DisplayName("should return 201 and created todo when request is valid")
        void shouldReturn201_whenRequestIsValid() throws Exception {
            // Given
            var request = new CreateTodoRequest("Buy milk", "Lactose-free");
            when(createTodoUseCase.createTodo(any(), any())).thenReturn(buildTodo(1L, "Buy milk", false));

            // When & Then
            mockMvc.perform(post("/api/todos")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(1L))
                    .andExpect(jsonPath("$.title").value("Buy milk"))
                    .andExpect(jsonPath("$.completed").value(false));
        }

        @Test
        @DisplayName("should return 400 when title is blank")
        void shouldReturn400_whenTitleIsBlank() throws Exception {
            // When & Then
            mockMvc.perform(post("/api/todos")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"title\":\"\"}"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("should return 400 when title is missing")
        void shouldReturn400_whenTitleIsMissing() throws Exception {
            // When & Then
            mockMvc.perform(post("/api/todos")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("should return 400 when title exceeds 100 characters")
        void shouldReturn400_whenTitleExceeds100Characters() throws Exception {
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
        void shouldReturn400_whenDescriptionExceeds500Characters() throws Exception {
            // Given
            var longDesc = "a".repeat(501);
            var request = new CreateTodoRequest("Buy milk", longDesc);

            // When & Then
            mockMvc.perform(post("/api/todos")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("GET /api/todos")
    class GetAll {

        @Test
        @DisplayName("should return 200 with paginated todos")
        void shouldReturn200_withPaginatedTodos() throws Exception {
            // Given
            var todos = List.of(buildTodo(1L, "Buy milk", false));
            when(getAllTodosUseCase.getAllTodos(any(Pageable.class), eq(null)))
                    .thenReturn(new PageImpl<>(todos));

            // When & Then
            mockMvc.perform(get("/api/todos").param("page", "0").param("size", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content[0].id").value(1L))
                    .andExpect(jsonPath("$.content[0].title").value("Buy milk"));
        }

        @Test
        @DisplayName("should return 200 with only completed todos when filter is true")
        void shouldReturn200_withCompletedTodos_whenFilterIsTrue() throws Exception {
            // Given
            var todos = List.of(buildTodo(1L, "Done task", true));
            when(getAllTodosUseCase.getAllTodos(any(Pageable.class), eq(true)))
                    .thenReturn(new PageImpl<>(todos));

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
            when(getTodoByIdUseCase.getTodoById(1L)).thenReturn(buildTodo(1L, "Buy milk", false));

            // When & Then
            mockMvc.perform(get("/api/todos/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(1L))
                    .andExpect(jsonPath("$.title").value("Buy milk"));
        }

        @Test
        @DisplayName("should return 404 when not found")
        void shouldReturn404_whenNotFound() throws Exception {
            // Given
            when(getTodoByIdUseCase.getTodoById(99L))
                    .thenThrow(new TodoNotFoundException(99L));

            // When & Then
            mockMvc.perform(get("/api/todos/99"))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("PUT /api/todos/{id}")
    class Update {

        @Test
        @DisplayName("should return 200 with updated todo when valid")
        void shouldReturn200_whenValid() throws Exception {
            // Given
            var request = new UpdateTodoRequest("Buy bread", "Whole grain");
            when(updateTodoUseCase.updateTodo(eq(1L), any(), any()))
                    .thenReturn(buildTodo(1L, "Buy bread", false));

            // When & Then
            mockMvc.perform(put("/api/todos/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.title").value("Buy bread"));
        }

        @Test
        @DisplayName("should return 404 when todo does not exist")
        void shouldReturn404_whenNotFound() throws Exception {
            // Given
            var request = new UpdateTodoRequest("Buy bread", null);
            when(updateTodoUseCase.updateTodo(eq(99L), any(), any()))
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
    class Complete {

        @Test
        @DisplayName("should return 200 with completed todo when pending")
        void shouldReturn200_whenPending() throws Exception {
            // Given
            when(completeTodoUseCase.completeTodo(1L)).thenReturn(buildTodo(1L, "Buy milk", true));

            // When & Then
            mockMvc.perform(patch("/api/todos/1/complete"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.completed").value(true));
        }

        @Test
        @DisplayName("should return 404 when todo does not exist")
        void shouldReturn404_whenNotFound() throws Exception {
            // Given
            when(completeTodoUseCase.completeTodo(99L))
                    .thenThrow(new TodoNotFoundException(99L));

            // When & Then
            mockMvc.perform(patch("/api/todos/99/complete"))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("should return 409 when todo is already completed")
        void shouldReturn409_whenAlreadyCompleted() throws Exception {
            // Given
            when(completeTodoUseCase.completeTodo(1L))
                    .thenThrow(new TodoAlreadyCompletedException(1L));

            // When & Then
            mockMvc.perform(patch("/api/todos/1/complete"))
                    .andExpect(status().isConflict());
        }
    }

    @Nested
    @DisplayName("DELETE /api/todos/{id}")
    class Delete {

        @Test
        @DisplayName("should return 204 when todo exists")
        void shouldReturn204_whenExists() throws Exception {
            // When & Then
            mockMvc.perform(delete("/api/todos/1"))
                    .andExpect(status().isNoContent());
            verify(deleteTodoUseCase).deleteTodo(1L);
        }

        @Test
        @DisplayName("should return 404 when todo does not exist")
        void shouldReturn404_whenNotFound() throws Exception {
            // Given
            doThrow(new TodoNotFoundException(99L)).when(deleteTodoUseCase).deleteTodo(99L);

            // When & Then
            mockMvc.perform(delete("/api/todos/99"))
                    .andExpect(status().isNotFound());
        }
    }
}
