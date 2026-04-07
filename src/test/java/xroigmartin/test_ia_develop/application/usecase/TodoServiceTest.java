package xroigmartin.test_ia_develop.application.usecase;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import xroigmartin.test_ia_develop.domain.exception.TodoAlreadyCompletedException;
import xroigmartin.test_ia_develop.domain.exception.TodoNotFoundException;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepositoryPort;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("TodoService unit tests")
class TodoServiceTest {

    @Mock
    private TodoRepositoryPort repository;

    @InjectMocks
    private TodoService sut;

    private Todo buildTodo(Long id, String title, boolean completed) {
        return new Todo(id, title, null, completed, LocalDateTime.now(), LocalDateTime.now());
    }

    @Nested
    @DisplayName("create()")
    class Create {

        @Test
        @DisplayName("should return saved todo when title and description are valid")
        void shouldReturnSavedTodo_whenValid() {
            // Given
            var saved = buildTodo(1L, "Comprar leche", false);
            when(repository.save(any())).thenReturn(saved);

            // When
            var result = sut.create("Comprar leche", "Sin lactosa");

            // Then
            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getTitle()).isEqualTo("Comprar leche");
            verify(repository).save(any());
        }
    }

    @Nested
    @DisplayName("getById()")
    class GetById {

        @Test
        @DisplayName("should return todo when it exists")
        void shouldReturnTodo_whenExists() {
            // Given
            var todo = buildTodo(1L, "Comprar leche", false);
            when(repository.findById(1L)).thenReturn(Optional.of(todo));

            // When
            var result = sut.getById(1L);

            // Then
            assertThat(result.getId()).isEqualTo(1L);
        }

        @Test
        @DisplayName("should throw TodoNotFoundException when todo does not exist")
        void shouldThrow_whenNotFound() {
            // Given
            when(repository.findById(anyLong())).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> sut.getById(99L))
                    .isInstanceOf(TodoNotFoundException.class)
                    .hasMessageContaining("99");
        }
    }

    @Nested
    @DisplayName("list()")
    class List {

        @Test
        @DisplayName("should return page of todos when called with pageable")
        void shouldReturnPageOfTodos_whenCalled() {
            // Given
            var todos = java.util.List.of(buildTodo(1L, "Tarea 1", false));
            var page = new PageImpl<>(todos);
            var pageable = PageRequest.of(0, 10);
            when(repository.findAll(null, pageable)).thenReturn(page);

            // When
            var result = sut.list(null, pageable);

            // Then
            assertThat(result.getContent()).hasSize(1);
            verify(repository).findAll(null, pageable);
        }

        @Test
        @DisplayName("should filter by completed=true when filter is provided")
        void shouldFilterByCompleted_whenFilterProvided() {
            // Given
            var todos = java.util.List.of(buildTodo(1L, "Tarea completada", true));
            var page = new PageImpl<>(todos);
            var pageable = PageRequest.of(0, 10);
            when(repository.findAll(true, pageable)).thenReturn(page);

            // When
            var result = sut.list(true, pageable);

            // Then
            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).isCompleted()).isTrue();
        }
    }

    @Nested
    @DisplayName("update()")
    class UpdateTest {

        @Test
        @DisplayName("should update and return todo when it exists")
        void shouldUpdateTodo_whenExists() {
            // Given
            var existing = buildTodo(1L, "Título viejo", false);
            var updated = buildTodo(1L, "Comprar pan", false);
            when(repository.findById(1L)).thenReturn(Optional.of(existing));
            when(repository.save(any())).thenReturn(updated);

            // When
            var result = sut.update(1L, "Comprar pan", "Integral");

            // Then
            assertThat(result.getTitle()).isEqualTo("Comprar pan");
            verify(repository).save(any());
        }

        @Test
        @DisplayName("should throw TodoNotFoundException when todo does not exist")
        void shouldThrow_whenNotFound() {
            // Given
            when(repository.findById(anyLong())).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> sut.update(99L, "Título", null))
                    .isInstanceOf(TodoNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("complete()")
    class CompleteTest {

        @Test
        @DisplayName("should mark todo as completed when it is pending")
        void shouldMarkAsCompleted_whenPending() {
            // Given
            var todo = buildTodo(1L, "Tarea pendiente", false);
            var completed = buildTodo(1L, "Tarea pendiente", true);
            when(repository.findById(1L)).thenReturn(Optional.of(todo));
            when(repository.save(any())).thenReturn(completed);

            // When
            var result = sut.complete(1L);

            // Then
            assertThat(result.isCompleted()).isTrue();
            verify(repository).save(any());
        }

        @Test
        @DisplayName("should throw TodoAlreadyCompletedException when already completed")
        void shouldThrow_whenAlreadyCompleted() {
            // Given
            var todo = buildTodo(1L, "Tarea completada", true);
            when(repository.findById(1L)).thenReturn(Optional.of(todo));

            // When & Then
            assertThatThrownBy(() -> sut.complete(1L))
                    .isInstanceOf(TodoAlreadyCompletedException.class);
        }

        @Test
        @DisplayName("should throw TodoNotFoundException when todo does not exist")
        void shouldThrow_whenNotFound() {
            // Given
            when(repository.findById(anyLong())).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> sut.complete(99L))
                    .isInstanceOf(TodoNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("delete()")
    class DeleteTest {

        @Test
        @DisplayName("should delete todo when it exists")
        void shouldDeleteTodo_whenExists() {
            // Given
            var todo = buildTodo(1L, "Tarea a borrar", false);
            when(repository.findById(1L)).thenReturn(Optional.of(todo));

            // When
            sut.delete(1L);

            // Then
            verify(repository).deleteById(1L);
        }

        @Test
        @DisplayName("should throw TodoNotFoundException when todo does not exist")
        void shouldThrow_whenNotFound() {
            // Given
            when(repository.findById(anyLong())).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> sut.delete(99L))
                    .isInstanceOf(TodoNotFoundException.class);
        }
    }
}
