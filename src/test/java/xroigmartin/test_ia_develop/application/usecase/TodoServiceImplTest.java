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
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoAlreadyCompletedException;
import xroigmartin.test_ia_develop.domain.model.TodoNotFoundException;
import xroigmartin.test_ia_develop.domain.port.out.TodoRepositoryPort;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("TodoServiceImpl unit tests")
class TodoServiceImplTest {

    @Mock
    private TodoRepositoryPort todoRepositoryPort;

    @InjectMocks
    private TodoServiceImpl sut;

    private Todo pendingTodo() {
        return new Todo(1L, "Comprar leche", "Sin lactosa", false,
                LocalDateTime.now(), LocalDateTime.now());
    }

    private Todo completedTodo() {
        return new Todo(1L, "Comprar leche", "Sin lactosa", true,
                LocalDateTime.now(), LocalDateTime.now());
    }

    @Nested
    @DisplayName("create()")
    class Create {

        @Test
        @DisplayName("should return saved todo when title and description are valid")
        void shouldReturnSavedTodo_whenValidInput() {
            // Given
            var saved = pendingTodo();
            when(todoRepositoryPort.save(any(Todo.class))).thenReturn(saved);

            // When
            var result = sut.create("Comprar leche", "Sin lactosa");

            // Then
            assertThat(result.getTitle()).isEqualTo("Comprar leche");
            assertThat(result.getDescription()).isEqualTo("Sin lactosa");
            assertThat(result.isCompleted()).isFalse();
            verify(todoRepositoryPort).save(any(Todo.class));
        }

        @Test
        @DisplayName("should return saved todo when description is null")
        void shouldReturnSavedTodo_whenDescriptionIsNull() {
            // Given
            var saved = new Todo(1L, "Tarea", null, false, LocalDateTime.now(), LocalDateTime.now());
            when(todoRepositoryPort.save(any(Todo.class))).thenReturn(saved);

            // When
            var result = sut.create("Tarea", null);

            // Then
            assertThat(result.getDescription()).isNull();
        }
    }

    @Nested
    @DisplayName("findById()")
    class FindById {

        @Test
        @DisplayName("should return todo when it exists")
        void shouldReturnTodo_whenExists() {
            // Given
            when(todoRepositoryPort.findById(1L)).thenReturn(Optional.of(pendingTodo()));

            // When
            var result = sut.findById(1L);

            // Then
            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getTitle()).isEqualTo("Comprar leche");
        }

        @Test
        @DisplayName("should throw TodoNotFoundException when todo does not exist")
        void shouldThrow_whenTodoNotFound() {
            // Given
            when(todoRepositoryPort.findById(99L)).thenReturn(Optional.empty());

            // When / Then
            assertThatThrownBy(() -> sut.findById(99L))
                    .isInstanceOf(TodoNotFoundException.class)
                    .hasMessageContaining("99");
        }
    }

    @Nested
    @DisplayName("findAll()")
    class FindAll {

        @Test
        @DisplayName("should return page of all todos when completed filter is null")
        void shouldReturnAllTodos_whenCompletedIsNull() {
            // Given
            var pageable = PageRequest.of(0, 10);
            var page = new PageImpl<>(List.of(pendingTodo(), completedTodo()));
            when(todoRepositoryPort.findAll(pageable, null)).thenReturn(page);

            // When
            var result = sut.findAll(pageable, null);

            // Then
            assertThat(result.getTotalElements()).isEqualTo(2);
        }

        @Test
        @DisplayName("should return only completed todos when completed filter is true")
        void shouldReturnOnlyCompleted_whenFilterIsTrue() {
            // Given
            var pageable = PageRequest.of(0, 10);
            var page = new PageImpl<>(List.of(completedTodo()));
            when(todoRepositoryPort.findAll(pageable, true)).thenReturn(page);

            // When
            var result = sut.findAll(pageable, true);

            // Then
            assertThat(result.getContent()).allMatch(Todo::isCompleted);
        }

        @Test
        @DisplayName("should return only pending todos when completed filter is false")
        void shouldReturnOnlyPending_whenFilterIsFalse() {
            // Given
            var pageable = PageRequest.of(0, 10);
            var page = new PageImpl<>(List.of(pendingTodo()));
            when(todoRepositoryPort.findAll(pageable, false)).thenReturn(page);

            // When
            var result = sut.findAll(pageable, false);

            // Then
            assertThat(result.getContent()).noneMatch(Todo::isCompleted);
        }
    }

    @Nested
    @DisplayName("update()")
    class Update {

        @Test
        @DisplayName("should update title and description when todo exists")
        void shouldUpdateTitleAndDescription_whenTodoExists() {
            // Given
            var existing = pendingTodo();
            var updated = new Todo(1L, "Comprar pan", null, false, LocalDateTime.now(), LocalDateTime.now());
            when(todoRepositoryPort.findById(1L)).thenReturn(Optional.of(existing));
            when(todoRepositoryPort.save(any(Todo.class))).thenReturn(updated);

            // When
            var result = sut.update(1L, "Comprar pan", null);

            // Then
            assertThat(result.getTitle()).isEqualTo("Comprar pan");
            verify(todoRepositoryPort).save(existing);
        }

        @Test
        @DisplayName("should throw TodoNotFoundException when todo does not exist")
        void shouldThrow_whenTodoNotFound() {
            // Given
            when(todoRepositoryPort.findById(99L)).thenReturn(Optional.empty());

            // When / Then
            assertThatThrownBy(() -> sut.update(99L, "Nuevo título", null))
                    .isInstanceOf(TodoNotFoundException.class);

            verify(todoRepositoryPort, never()).save(any());
        }
    }

    @Nested
    @DisplayName("complete()")
    class Complete {

        @Test
        @DisplayName("should mark todo as completed when pending")
        void shouldMarkAsCompleted_whenPending() {
            // Given
            var pending = pendingTodo();
            when(todoRepositoryPort.findById(1L)).thenReturn(Optional.of(pending));
            when(todoRepositoryPort.save(any(Todo.class))).thenAnswer(inv -> inv.getArgument(0));

            // When
            var result = sut.complete(1L);

            // Then
            assertThat(result.isCompleted()).isTrue();
            verify(todoRepositoryPort).save(pending);
        }

        @Test
        @DisplayName("should throw TodoAlreadyCompletedException when already completed")
        void shouldThrow_whenAlreadyCompleted() {
            // Given
            var completed = completedTodo();
            when(todoRepositoryPort.findById(1L)).thenReturn(Optional.of(completed));

            // When / Then
            assertThatThrownBy(() -> sut.complete(1L))
                    .isInstanceOf(TodoAlreadyCompletedException.class);

            verify(todoRepositoryPort, never()).save(any());
        }

        @Test
        @DisplayName("should throw TodoNotFoundException when todo does not exist")
        void shouldThrow_whenTodoNotFound() {
            // Given
            when(todoRepositoryPort.findById(anyLong())).thenReturn(Optional.empty());

            // When / Then
            assertThatThrownBy(() -> sut.complete(99L))
                    .isInstanceOf(TodoNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("deleteById()")
    class DeleteById {

        @Test
        @DisplayName("should delete todo when it exists")
        void shouldDeleteTodo_whenExists() {
            // Given
            when(todoRepositoryPort.findById(1L)).thenReturn(Optional.of(pendingTodo()));

            // When
            sut.deleteById(1L);

            // Then
            verify(todoRepositoryPort).deleteById(1L);
        }

        @Test
        @DisplayName("should throw TodoNotFoundException when todo does not exist")
        void shouldThrow_whenTodoNotFound() {
            // Given
            when(todoRepositoryPort.findById(99L)).thenReturn(Optional.empty());

            // When / Then
            assertThatThrownBy(() -> sut.deleteById(99L))
                    .isInstanceOf(TodoNotFoundException.class);

            verify(todoRepositoryPort, never()).deleteById(anyLong());
        }
    }
}
