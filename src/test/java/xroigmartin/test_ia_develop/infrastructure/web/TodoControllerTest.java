package xroigmartin.test_ia_develop.infrastructure.web;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoAlreadyCompletedException;
import xroigmartin.test_ia_develop.domain.model.TodoNotFoundException;
import xroigmartin.test_ia_develop.domain.port.in.TodoService;
import xroigmartin.test_ia_develop.infrastructure.web.dto.CreateTodoRequest;
import xroigmartin.test_ia_develop.infrastructure.web.dto.UpdateTodoRequest;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TodoController.class)
@DisplayName("TodoController tests")
class TodoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private TodoService todoService;

    private Todo todoStub(Long id, String title, String description, boolean completed) {
        return new Todo(id, title, description, completed,
                LocalDateTime.of(2026, 3, 31, 10, 0),
                LocalDateTime.of(2026, 3, 31, 10, 0));
    }

    @Nested
    @DisplayName("POST /todos")
    class Create {

        @Test
        @DisplayName("should return 201 and created todo when request is valid")
        void shouldReturn201_whenRequestIsValid() throws Exception {
            // Given
            var request = new CreateTodoRequest("Comprar leche", "Sin lactosa");
            when(todoService.create("Comprar leche", "Sin lactosa"))
                    .thenReturn(todoStub(1L, "Comprar leche", "Sin lactosa", false));

            // When & Then
            mockMvc.perform(post("/todos")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(1L))
                    .andExpect(jsonPath("$.title").value("Comprar leche"))
                    .andExpect(jsonPath("$.description").value("Sin lactosa"))
                    .andExpect(jsonPath("$.completed").value(false));
        }

        @Test
        @DisplayName("should return 400 when title is missing")
        void shouldReturn400_whenTitleIsMissing() throws Exception {
            // When & Then
            mockMvc.perform(post("/todos")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"description\":\"Sin lactosa\"}"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("should return 400 when title exceeds 100 characters")
        void shouldReturn400_whenTitleExceeds100Characters() throws Exception {
            // Given
            var longTitle = "A".repeat(101);
            var request = new CreateTodoRequest(longTitle, null);

            // When & Then
            mockMvc.perform(post("/todos")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("should return 400 when description exceeds 500 characters")
        void shouldReturn400_whenDescriptionExceeds500Characters() throws Exception {
            // Given
            var longDesc = "B".repeat(501);
            var request = new CreateTodoRequest("Título válido", longDesc);

            // When & Then
            mockMvc.perform(post("/todos")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("GET /todos")
    class FindAll {

        @Test
        @DisplayName("should return 200 with page of todos when no filter")
        void shouldReturn200WithPage_whenNoFilter() throws Exception {
            // Given
            var todos = List.of(
                    todoStub(1L, "Tarea 1", null, false),
                    todoStub(2L, "Tarea 2", null, true)
            );
            when(todoService.findAll(any(Pageable.class), isNull()))
                    .thenReturn(new PageImpl<>(todos));

            // When & Then
            mockMvc.perform(get("/todos").param("page", "0").param("size", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.content[0].id").value(1L))
                    .andExpect(jsonPath("$.content[1].id").value(2L));
        }

        @Test
        @DisplayName("should return 200 with only completed todos when filter is true")
        void shouldReturn200WithCompleted_whenFilterIsTrue() throws Exception {
            // Given
            var todos = List.of(todoStub(2L, "Completada", null, true));
            when(todoService.findAll(any(Pageable.class), eq(true)))
                    .thenReturn(new PageImpl<>(todos));

            // When & Then
            mockMvc.perform(get("/todos").param("completed", "true"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content[0].completed").value(true));
        }

        @Test
        @DisplayName("should return 200 with only pending todos when filter is false")
        void shouldReturn200WithPending_whenFilterIsFalse() throws Exception {
            // Given
            var todos = List.of(todoStub(1L, "Pendiente", null, false));
            when(todoService.findAll(any(Pageable.class), eq(false)))
                    .thenReturn(new PageImpl<>(todos));

            // When & Then
            mockMvc.perform(get("/todos").param("completed", "false"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content[0].completed").value(false));
        }
    }

    @Nested
    @DisplayName("GET /todos/{id}")
    class FindById {

        @Test
        @DisplayName("should return 200 and todo when found")
        void shouldReturn200_whenFound() throws Exception {
            // Given
            when(todoService.findById(1L)).thenReturn(todoStub(1L, "Comprar leche", "Sin lactosa", false));

            // When & Then
            mockMvc.perform(get("/todos/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(1L))
                    .andExpect(jsonPath("$.title").value("Comprar leche"));
        }

        @Test
        @DisplayName("should return 404 when todo not found")
        void shouldReturn404_whenNotFound() throws Exception {
            // Given
            when(todoService.findById(99L)).thenThrow(new TodoNotFoundException(99L));

            // When & Then
            mockMvc.perform(get("/todos/99"))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("PUT /todos/{id}")
    class Update {

        @Test
        @DisplayName("should return 200 and updated todo when request is valid")
        void shouldReturn200_whenUpdateIsValid() throws Exception {
            // Given
            var request = new UpdateTodoRequest("Comprar pan", null);
            when(todoService.update(eq(1L), eq("Comprar pan"), isNull()))
                    .thenReturn(todoStub(1L, "Comprar pan", null, false));

            // When & Then
            mockMvc.perform(put("/todos/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.title").value("Comprar pan"));
        }

        @Test
        @DisplayName("should return 404 when todo not found")
        void shouldReturn404_whenNotFound() throws Exception {
            // Given
            var request = new UpdateTodoRequest("Nuevo título", null);
            when(todoService.update(eq(99L), anyString(), any()))
                    .thenThrow(new TodoNotFoundException(99L));

            // When & Then
            mockMvc.perform(put("/todos/99")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("PATCH /todos/{id}/complete")
    class Complete {

        @Test
        @DisplayName("should return 200 and completed todo when pending")
        void shouldReturn200_whenTodoPending() throws Exception {
            // Given
            when(todoService.complete(1L)).thenReturn(todoStub(1L, "Comprar leche", null, true));

            // When & Then
            mockMvc.perform(patch("/todos/1/complete"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.completed").value(true));
        }

        @Test
        @DisplayName("should return 409 when todo already completed")
        void shouldReturn409_whenAlreadyCompleted() throws Exception {
            // Given
            when(todoService.complete(1L))
                    .thenThrow(new TodoAlreadyCompletedException("Todo is already completed"));

            // When & Then
            mockMvc.perform(patch("/todos/1/complete"))
                    .andExpect(status().isConflict());
        }

        @Test
        @DisplayName("should return 404 when todo not found")
        void shouldReturn404_whenNotFound() throws Exception {
            // Given
            when(todoService.complete(99L)).thenThrow(new TodoNotFoundException(99L));

            // When & Then
            mockMvc.perform(patch("/todos/99/complete"))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("DELETE /todos/{id}")
    class DeleteById {

        @Test
        @DisplayName("should return 204 when todo is deleted successfully")
        void shouldReturn204_whenDeletedSuccessfully() throws Exception {
            // Given
            doNothing().when(todoService).deleteById(1L);

            // When & Then
            mockMvc.perform(delete("/todos/1"))
                    .andExpect(status().isNoContent());
        }

        @Test
        @DisplayName("should return 404 when todo not found")
        void shouldReturn404_whenNotFound() throws Exception {
            // Given
            doThrow(new TodoNotFoundException(99L)).when(todoService).deleteById(99L);

            // When & Then
            mockMvc.perform(delete("/todos/99"))
                    .andExpect(status().isNotFound());
        }
    }
}
