package xroigmartin.test_ia_develop.infrastructure.web;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import xroigmartin.test_ia_develop.domain.model.Todo;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.domain.port.in.CompleteTodoUseCase;
import xroigmartin.test_ia_develop.domain.port.in.CreateTodoCommand;
import xroigmartin.test_ia_develop.domain.port.in.CreateTodoUseCase;
import xroigmartin.test_ia_develop.domain.port.in.DeleteTodoUseCase;
import xroigmartin.test_ia_develop.domain.port.in.GetAllTodosUseCase;
import xroigmartin.test_ia_develop.domain.port.in.GetTodoByIdUseCase;
import xroigmartin.test_ia_develop.domain.port.in.UpdateTodoCommand;
import xroigmartin.test_ia_develop.domain.port.in.UpdateTodoUseCase;
import xroigmartin.test_ia_develop.infrastructure.web.dto.CreateTodoRequest;
import xroigmartin.test_ia_develop.infrastructure.web.dto.TodoResponse;
import xroigmartin.test_ia_develop.infrastructure.web.dto.UpdateTodoRequest;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/todos")
public class TodoController {

    private final GetAllTodosUseCase getAllTodosUseCase;
    private final GetTodoByIdUseCase getTodoByIdUseCase;
    private final CreateTodoUseCase createTodoUseCase;
    private final UpdateTodoUseCase updateTodoUseCase;
    private final CompleteTodoUseCase completeTodoUseCase;
    private final DeleteTodoUseCase deleteTodoUseCase;

    public TodoController(GetAllTodosUseCase getAllTodosUseCase,
                          GetTodoByIdUseCase getTodoByIdUseCase,
                          CreateTodoUseCase createTodoUseCase,
                          UpdateTodoUseCase updateTodoUseCase,
                          CompleteTodoUseCase completeTodoUseCase,
                          DeleteTodoUseCase deleteTodoUseCase) {
        this.getAllTodosUseCase = getAllTodosUseCase;
        this.getTodoByIdUseCase = getTodoByIdUseCase;
        this.createTodoUseCase = createTodoUseCase;
        this.updateTodoUseCase = updateTodoUseCase;
        this.completeTodoUseCase = completeTodoUseCase;
        this.deleteTodoUseCase = deleteTodoUseCase;
    }

    @GetMapping
    public ResponseEntity<List<TodoResponse>> getAll() {
        var todos = getAllTodosUseCase.getAllTodos();
        return ResponseEntity.ok(todos.stream().map(this::toResponse).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TodoResponse> getById(@PathVariable UUID id) {
        var todo = getTodoByIdUseCase.getTodoById(new TodoId(id));
        return ResponseEntity.ok(toResponse(todo));
    }

    @PostMapping
    public ResponseEntity<TodoResponse> create(@Valid @RequestBody CreateTodoRequest request) {
        var todo = createTodoUseCase.createTodo(new CreateTodoCommand(request.title(), request.description()));
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(todo));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TodoResponse> update(@PathVariable UUID id,
                                               @Valid @RequestBody UpdateTodoRequest request) {
        var todo = updateTodoUseCase.updateTodo(new UpdateTodoCommand(new TodoId(id), request.title(), request.description()));
        return ResponseEntity.ok(toResponse(todo));
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<TodoResponse> complete(@PathVariable UUID id) {
        var todo = completeTodoUseCase.completeTodo(new TodoId(id));
        return ResponseEntity.ok(toResponse(todo));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        deleteTodoUseCase.deleteTodo(new TodoId(id));
        return ResponseEntity.noContent().build();
    }

    private TodoResponse toResponse(Todo todo) {
        return new TodoResponse(
                todo.id().value(),
                todo.title().value(),
                todo.description(),
                todo.isCompleted(),
                todo.createdAt(),
                todo.updatedAt()
        );
    }
}
