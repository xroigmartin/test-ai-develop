package xroigmartin.test_ia_develop.application.usecase;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import xroigmartin.test_ia_develop.domain.exception.TodoNotFoundException;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TodoApplicationServiceTest {

    @Mock
    private TodoRepository todoRepository;

    private TodoApplicationService service;

    @BeforeEach
    void setUp() {
        service = new TodoApplicationService(todoRepository);
    }

    @Test
    void shouldCreateTodo() {
        Todo saved = Todo.create("Comprar leche", "Sin lactosa");
        saved.setId(new TodoId(1L));
        when(todoRepository.save(any(Todo.class))).thenReturn(saved);

        Todo result = service.createTodo("Comprar leche", "Sin lactosa");

        assertThat(result.getId().value()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("Comprar leche");
        assertThat(result.isCompleted()).isFalse();
    }

    @Test
    void shouldThrowWhenCreatingTodoWithBlankTitle() {
        assertThatThrownBy(() -> service.createTodo("", "desc"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldThrowWhenCreatingTodoWithTitleOver100Chars() {
        assertThatThrownBy(() -> service.createTodo("a".repeat(101), null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldThrowWhenCreatingTodoWithDescriptionOver500Chars() {
        assertThatThrownBy(() -> service.createTodo("Valid", "a".repeat(501)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldGetTodoById() {
        Todo todo = Todo.create("Tarea", null);
        todo.setId(new TodoId(1L));
        when(todoRepository.findById(1L)).thenReturn(Optional.of(todo));

        Todo result = service.getTodoById(1L);

        assertThat(result.getId().value()).isEqualTo(1L);
    }

    @Test
    void shouldThrowWhenTodoNotFoundById() {
        when(todoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getTodoById(99L))
                .isInstanceOf(TodoNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void shouldGetAllTodosPaginated() {
        PageRequest pageable = PageRequest.of(0, 10);
        Page<Todo> page = new PageImpl<>(List.of(Todo.create("T1", null)));
        when(todoRepository.findAll(null, pageable)).thenReturn(page);

        Page<Todo> result = service.getAllTodos(null, pageable);

        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    void shouldFilterTodosByCompleted() {
        PageRequest pageable = PageRequest.of(0, 10);
        Todo completed = Todo.create("Completada", null);
        completed.markAsCompleted();
        Page<Todo> page = new PageImpl<>(List.of(completed));
        when(todoRepository.findAll(eq(true), eq(pageable))).thenReturn(page);

        Page<Todo> result = service.getAllTodos(true, pageable);

        assertThat(result.getContent()).allMatch(Todo::isCompleted);
    }

    @Test
    void shouldUpdateTodo() {
        Todo existing = Todo.create("Original", "desc");
        existing.setId(new TodoId(1L));
        when(todoRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(todoRepository.save(any(Todo.class))).thenAnswer(inv -> inv.getArgument(0));

        Todo result = service.updateTodo(1L, "Comprar pan", "Con semillas");

        assertThat(result.getTitle()).isEqualTo("Comprar pan");
        assertThat(result.getDescription()).isEqualTo("Con semillas");
    }

    @Test
    void shouldThrowWhenUpdatingNonExistentTodo() {
        when(todoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.updateTodo(99L, "title", null))
                .isInstanceOf(TodoNotFoundException.class);
    }

    @Test
    void shouldCompleteTodo() {
        Todo todo = Todo.create("Tarea", null);
        todo.setId(new TodoId(1L));
        when(todoRepository.findById(1L)).thenReturn(Optional.of(todo));
        when(todoRepository.save(any(Todo.class))).thenAnswer(inv -> inv.getArgument(0));

        Todo result = service.completeTodo(1L);

        assertThat(result.isCompleted()).isTrue();
    }

    @Test
    void shouldThrowWhenCompletingNonExistentTodo() {
        when(todoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.completeTodo(99L))
                .isInstanceOf(TodoNotFoundException.class);
    }

    @Test
    void shouldDeleteTodo() {
        when(todoRepository.existsById(1L)).thenReturn(true);

        service.deleteTodo(1L);

        verify(todoRepository).deleteById(1L);
    }

    @Test
    void shouldThrowWhenDeletingNonExistentTodo() {
        when(todoRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> service.deleteTodo(99L))
                .isInstanceOf(TodoNotFoundException.class);
    }
}
