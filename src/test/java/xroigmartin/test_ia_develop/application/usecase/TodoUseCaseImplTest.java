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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("TodoUseCaseImpl unit tests")
class TodoUseCaseImplTest {

    @Mock
    private TodoRepositoryPort repository;

    @InjectMocks
    private TodoUseCaseImpl sut;

    private Todo buildTodo(Long id, String title, boolean completed) {
        return new Todo(id, title, "description", completed,
                LocalDateTime.now(), LocalDateTime.now());
    }

    @Nested
    @DisplayName("createTodo()")
    class CreateTodo {

        @Test
        @DisplayName("should save and return the created todo")
        void shouldSaveAndReturnTodo_whenValid() {
            // Given
            var saved = buildTodo(1L, "Buy milk", false);
            when(repository.save(any())).thenReturn(saved);

            // When
            var result = sut.createTodo("Buy milk", "Lactose-free");

            // Then
            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getTitle()).isEqualTo("Buy milk");
            verify(repository).save(any());
        }
    }

    @Nested
    @DisplayName("getAllTodos()")
    class GetAllTodos {

        @Test
        @DisplayName("should return paginated todos without filter")
        void shouldReturnPaginatedTodos_withoutFilter() {
            // Given
            var pageable = PageRequest.of(0, 10);
            var todos = List.of(buildTodo(1L, "Buy milk", false));
            when(repository.findAll(pageable, null)).thenReturn(new PageImpl<>(todos));

            // When
            var result = sut.getAllTodos(pageable, null);

            // Then
            assertThat(result.getContent()).hasSize(1);
            verify(repository).findAll(pageable, null);
        }

        @Test
        @DisplayName("should return only completed todos when filter is true")
        void shouldReturnCompletedTodos_whenFilterIsTrue() {
            // Given
            var pageable = PageRequest.of(0, 10);
            var todos = List.of(buildTodo(1L, "Buy milk", true));
            when(repository.findAll(pageable, true)).thenReturn(new PageImpl<>(todos));

            // When
            var result = sut.getAllTodos(pageable, true);

            // Then
            assertThat(result.getContent()).allMatch(Todo::isCompleted);
            verify(repository).findAll(pageable, true);
        }
    }

    @Nested
    @DisplayName("getTodoById()")
    class GetTodoById {

        @Test
        @DisplayName("should return todo when it exists")
        void shouldReturnTodo_whenExists() {
            // Given
            var todo = buildTodo(1L, "Buy milk", false);
            when(repository.findById(1L)).thenReturn(Optional.of(todo));

            // When
            var result = sut.getTodoById(1L);

            // Then
            assertThat(result.getId()).isEqualTo(1L);
        }

        @Test
        @DisplayName("should throw TodoNotFoundException when not found")
        void shouldThrow_whenNotFound() {
            // Given
            when(repository.findById(99L)).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> sut.getTodoById(99L))
                    .isInstanceOf(TodoNotFoundException.class)
                    .hasMessageContaining("99");
        }
    }

    @Nested
    @DisplayName("updateTodo()")
    class UpdateTodo {

        @Test
        @DisplayName("should update and return updated todo")
        void shouldUpdateAndReturnTodo_whenExists() {
            // Given
            var todo = buildTodo(1L, "Buy milk", false);
            var updated = buildTodo(1L, "Buy bread", false);
            when(repository.findById(1L)).thenReturn(Optional.of(todo));
            when(repository.save(any())).thenReturn(updated);

            // When
            var result = sut.updateTodo(1L, "Buy bread", "Whole grain");

            // Then
            assertThat(result.getTitle()).isEqualTo("Buy bread");
            verify(repository).save(any());
        }

        @Test
        @DisplayName("should throw TodoNotFoundException when todo does not exist")
        void shouldThrow_whenNotFound() {
            // Given
            when(repository.findById(99L)).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> sut.updateTodo(99L, "title", null))
                    .isInstanceOf(TodoNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("completeTodo()")
    class CompleteTodo {

        @Test
        @DisplayName("should complete and return todo when pending")
        void shouldCompleteAndReturnTodo_whenPending() {
            // Given
            var todo = buildTodo(1L, "Buy milk", false);
            var completed = buildTodo(1L, "Buy milk", true);
            when(repository.findById(1L)).thenReturn(Optional.of(todo));
            when(repository.save(any())).thenReturn(completed);

            // When
            var result = sut.completeTodo(1L);

            // Then
            assertThat(result.isCompleted()).isTrue();
            verify(repository).save(any());
        }

        @Test
        @DisplayName("should throw TodoAlreadyCompletedException when already completed")
        void shouldThrow_whenAlreadyCompleted() {
            // Given
            var todo = buildTodo(1L, "Buy milk", true);
            when(repository.findById(1L)).thenReturn(Optional.of(todo));

            // When & Then
            assertThatThrownBy(() -> sut.completeTodo(1L))
                    .isInstanceOf(TodoAlreadyCompletedException.class);
        }
    }

    @Nested
    @DisplayName("deleteTodo()")
    class DeleteTodo {

        @Test
        @DisplayName("should call repository deleteById")
        void shouldCallDeleteById_whenExists() {
            // When
            sut.deleteTodo(1L);

            // Then
            verify(repository).deleteById(1L);
        }
    }
}
