package xroigmartin.test_ia_develop.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import tools.jackson.databind.ObjectMapper;
import xroigmartin.test_ia_develop.dto.CreateTodoRequest;
import xroigmartin.test_ia_develop.dto.TodoResponse;
import xroigmartin.test_ia_develop.dto.UpdateTodoRequest;
import xroigmartin.test_ia_develop.exception.TodoAlreadyCompletedException;
import xroigmartin.test_ia_develop.exception.TodoNotFoundException;
import xroigmartin.test_ia_develop.service.TodoService;

import org.springframework.test.web.servlet.MockMvc;

import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TodoController.class)
class TodoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private TodoService todoService;

    private TodoResponse buildResponse(Long id, String title, boolean completed) {
        return new TodoResponse(id, title, null, completed, null, null);
    }

    @Test
    void should_return_201_when_creating_todo() throws Exception {
        var request = new CreateTodoRequest("Tarea nueva", null);
        var response = buildResponse(1L, "Tarea nueva", false);
        when(todoService.create(any())).thenReturn(response);

        mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Tarea nueva"))
                .andExpect(jsonPath("$.completed").value(false));
    }

    @Test
    void should_return_200_with_all_todos_paginated() throws Exception {
        var items = List.of(buildResponse(1L, "T1", false), buildResponse(2L, "T2", true));
        when(todoService.findAll(any(Pageable.class), eq(null))).thenReturn(new PageImpl<>(items));

        mockMvc.perform(get("/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].title").value("T1"))
                .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    void should_return_200_with_filtered_todos() throws Exception {
        var items = List.of(buildResponse(1L, "T1", true));
        when(todoService.findAll(any(Pageable.class), eq(true))).thenReturn(new PageImpl<>(items));

        mockMvc.perform(get("/todos").param("completed", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void should_return_200_when_finding_todo_by_id() throws Exception {
        when(todoService.findById(1L)).thenReturn(buildResponse(1L, "Tarea", false));

        mockMvc.perform(get("/todos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Tarea"));
    }

    @Test
    void should_return_404_when_todo_not_found() throws Exception {
        when(todoService.findById(99L)).thenThrow(new TodoNotFoundException(99L));

        mockMvc.perform(get("/todos/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void should_return_200_when_updating_todo() throws Exception {
        var request = new UpdateTodoRequest("Actualizada", "Nueva desc");
        var response = new TodoResponse(1L, "Actualizada", "Nueva desc", false, null, null);
        when(todoService.update(eq(1L), any())).thenReturn(response);

        mockMvc.perform(put("/todos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Actualizada"));
    }

    @Test
    void should_return_200_when_completing_todo() throws Exception {
        when(todoService.complete(1L)).thenReturn(buildResponse(1L, "Tarea", true));

        mockMvc.perform(patch("/todos/1/complete"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completed").value(true));
    }

    @Test
    void should_return_204_when_deleting_todo() throws Exception {
        doNothing().when(todoService).delete(1L);

        mockMvc.perform(delete("/todos/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void should_return_404_when_deleting_nonexistent_todo() throws Exception {
        doThrow(new TodoNotFoundException(99L)).when(todoService).delete(99L);

        mockMvc.perform(delete("/todos/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void should_return_409_when_completing_already_completed_todo() throws Exception {
        when(todoService.complete(1L)).thenThrow(new TodoAlreadyCompletedException(1L));

        mockMvc.perform(patch("/todos/1/complete"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void should_return_400_when_title_is_blank() throws Exception {
        var request = new CreateTodoRequest("", null);

        mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.errors.title").exists());
    }

    @Test
    void should_return_400_when_title_exceeds_max_length() throws Exception {
        var request = new CreateTodoRequest("A".repeat(101), null);

        mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists());
    }

    @Test
    void should_return_400_when_description_exceeds_max_length() throws Exception {
        var request = new CreateTodoRequest("Válida", "D".repeat(501));

        mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.description").exists());
    }

    @Test
    void should_return_400_when_updating_with_blank_title() throws Exception {
        var request = new UpdateTodoRequest("", "Desc");

        mockMvc.perform(put("/todos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists());
    }
}
