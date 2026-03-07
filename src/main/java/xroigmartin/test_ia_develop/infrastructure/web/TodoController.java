package xroigmartin.test_ia_develop.infrastructure.web;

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
import jakarta.validation.Valid;
import xroigmartin.test_ia_develop.domain.port.in.CompleteTodoUseCase;
import xroigmartin.test_ia_develop.domain.port.in.CreateTodoUseCase;
import xroigmartin.test_ia_develop.domain.port.in.DeleteTodoUseCase;
import xroigmartin.test_ia_develop.domain.port.in.GetTodoByIdUseCase;
import xroigmartin.test_ia_develop.domain.port.in.ListTodosUseCase;
import xroigmartin.test_ia_develop.domain.port.in.UpdateTodoUseCase;
import xroigmartin.test_ia_develop.domain.port.in.command.CreateTodoCommand;
import xroigmartin.test_ia_develop.domain.port.in.command.UpdateTodoCommand;
import xroigmartin.test_ia_develop.infrastructure.web.dto.CreateTodoRequest;
import xroigmartin.test_ia_develop.infrastructure.web.dto.TodoResponse;
import xroigmartin.test_ia_develop.infrastructure.web.dto.UpdateTodoRequest;
import xroigmartin.test_ia_develop.infrastructure.web.mapper.TodoWebMapper;

import java.util.List;

@RestController
@RequestMapping("/todos")
public class TodoController {

    private final CreateTodoUseCase createTodoUseCase;
    private final GetTodoByIdUseCase getTodoByIdUseCase;
    private final ListTodosUseCase listTodosUseCase;
    private final UpdateTodoUseCase updateTodoUseCase;
    private final CompleteTodoUseCase completeTodoUseCase;
    private final DeleteTodoUseCase deleteTodoUseCase;
    private final TodoWebMapper todoWebMapper;

    public TodoController(CreateTodoUseCase createTodoUseCase,
                          GetTodoByIdUseCase getTodoByIdUseCase,
                          ListTodosUseCase listTodosUseCase,
                          UpdateTodoUseCase updateTodoUseCase,
                          CompleteTodoUseCase completeTodoUseCase,
                          DeleteTodoUseCase deleteTodoUseCase,
                          TodoWebMapper todoWebMapper) {
        this.createTodoUseCase = createTodoUseCase;
        this.getTodoByIdUseCase = getTodoByIdUseCase;
        this.listTodosUseCase = listTodosUseCase;
        this.updateTodoUseCase = updateTodoUseCase;
        this.completeTodoUseCase = completeTodoUseCase;
        this.deleteTodoUseCase = deleteTodoUseCase;
        this.todoWebMapper = todoWebMapper;
    }

    @GetMapping
    public ResponseEntity<List<TodoResponse>> listTodos() {
        var todos = listTodosUseCase.execute().stream()
                .map(todoWebMapper::toResponse)
                .toList();
        return ResponseEntity.ok(todos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TodoResponse> getTodoById(@PathVariable String id) {
        var todo = getTodoByIdUseCase.execute(id);
        return ResponseEntity.ok(todoWebMapper.toResponse(todo));
    }

    @PostMapping
    public ResponseEntity<TodoResponse> createTodo(@Valid @RequestBody CreateTodoRequest request) {
        var command = new CreateTodoCommand(request.title(), request.description());
        var todo = createTodoUseCase.execute(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(todoWebMapper.toResponse(todo));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TodoResponse> updateTodo(@PathVariable String id,
                                                   @Valid @RequestBody UpdateTodoRequest request) {
        var command = new UpdateTodoCommand(id, request.title(), request.description());
        var todo = updateTodoUseCase.execute(command);
        return ResponseEntity.ok(todoWebMapper.toResponse(todo));
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<TodoResponse> completeTodo(@PathVariable String id) {
        var todo = completeTodoUseCase.execute(id);
        return ResponseEntity.ok(todoWebMapper.toResponse(todo));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTodo(@PathVariable String id) {
        deleteTodoUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }
}
