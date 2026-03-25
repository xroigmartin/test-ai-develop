package xroigmartin.test_ia_develop.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import xroigmartin.test_ia_develop.dto.CreateTodoRequest;
import xroigmartin.test_ia_develop.dto.TodoResponse;
import xroigmartin.test_ia_develop.dto.UpdateTodoRequest;
import xroigmartin.test_ia_develop.entity.Todo;
import xroigmartin.test_ia_develop.exception.TodoAlreadyCompletedException;
import xroigmartin.test_ia_develop.exception.TodoNotFoundException;
import xroigmartin.test_ia_develop.repository.TodoRepository;

import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TodoServiceTest {

    @Mock
    private TodoRepository todoRepository;

    @InjectMocks
    private TodoServiceImpl todoService;

    @Test
    void should_create_todo_successfully() {
        var request = new CreateTodoRequest("Tarea nueva", "Descripción");
        var saved = Todo.builder().id(1L).title("Tarea nueva").description("Descripción").completed(false).build();
        when(todoRepository.save(any(Todo.class))).thenReturn(saved);

        TodoResponse result = todoService.create(request);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.title()).isEqualTo("Tarea nueva");
        assertThat(result.completed()).isFalse();
        verify(todoRepository).save(any(Todo.class));
    }

    @Test
    void should_find_todo_by_id_when_exists() {
        var todo = Todo.builder().id(1L).title("Tarea").completed(false).build();
        when(todoRepository.findById(1L)).thenReturn(Optional.of(todo));

        TodoResponse result = todoService.findById(1L);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.title()).isEqualTo("Tarea");
    }

    @Test
    void should_throw_not_found_when_finding_nonexistent_todo() {
        when(todoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> todoService.findById(99L))
                .isInstanceOf(TodoNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void should_return_all_todos_paginated() {
        var pageable = PageRequest.of(0, 10);
        var todos = List.of(
                Todo.builder().id(1L).title("T1").completed(false).build(),
                Todo.builder().id(2L).title("T2").completed(true).build()
        );
        when(todoRepository.findAll(pageable)).thenReturn(new PageImpl<>(todos));

        var result = todoService.findAll(pageable, null);

        assertThat(result.getTotalElements()).isEqualTo(2);
        assertThat(result.getContent().get(0).title()).isEqualTo("T1");
    }

    @Test
    void should_return_filtered_todos_by_completed() {
        var pageable = PageRequest.of(0, 10);
        var todos = List.of(Todo.builder().id(1L).title("T1").completed(true).build());
        when(todoRepository.findByCompleted(true, pageable)).thenReturn(new PageImpl<>(todos));

        var result = todoService.findAll(pageable, true);

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).completed()).isTrue();
    }

    @Test
    void should_update_todo_successfully() {
        var todo = Todo.builder().id(1L).title("Vieja").description("Desc vieja").completed(false).build();
        var request = new UpdateTodoRequest("Nueva", "Desc nueva");
        when(todoRepository.findById(1L)).thenReturn(Optional.of(todo));

        TodoResponse result = todoService.update(1L, request);

        assertThat(result.title()).isEqualTo("Nueva");
        assertThat(result.description()).isEqualTo("Desc nueva");
    }

    @Test
    void should_throw_not_found_when_updating_nonexistent_todo() {
        when(todoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> todoService.update(99L, new UpdateTodoRequest("T", "D")))
                .isInstanceOf(TodoNotFoundException.class);
    }

    @Test
    void should_complete_todo_successfully() {
        var todo = Todo.builder().id(1L).title("Tarea").completed(false).build();
        when(todoRepository.findById(1L)).thenReturn(Optional.of(todo));

        TodoResponse result = todoService.complete(1L);

        assertThat(result.completed()).isTrue();
    }

    @Test
    void should_throw_not_found_when_completing_nonexistent_todo() {
        when(todoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> todoService.complete(99L))
                .isInstanceOf(TodoNotFoundException.class);
    }

    @Test
    void should_throw_already_completed_when_completing_completed_todo() {
        var todo = Todo.builder().id(1L).title("Tarea").completed(true).build();
        when(todoRepository.findById(1L)).thenReturn(Optional.of(todo));

        assertThatThrownBy(() -> todoService.complete(1L))
                .isInstanceOf(TodoAlreadyCompletedException.class)
                .hasMessageContaining("1");
    }

    @Test
    void should_delete_todo_successfully() {
        var todo = Todo.builder().id(1L).title("Tarea").completed(false).build();
        when(todoRepository.findById(1L)).thenReturn(Optional.of(todo));

        todoService.delete(1L);

        verify(todoRepository).delete(todo);
    }

    @Test
    void should_throw_not_found_when_deleting_nonexistent_todo() {
        when(todoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> todoService.delete(99L))
                .isInstanceOf(TodoNotFoundException.class);
    }
}
