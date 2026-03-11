package xroigmartin.test_ia_develop.infrastructure.web.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import xroigmartin.test_ia_develop.domain.model.TodoId;
import xroigmartin.test_ia_develop.domain.port.in.*;
import xroigmartin.test_ia_develop.infrastructure.web.dto.CreateTodoRequest;
import xroigmartin.test_ia_develop.infrastructure.web.dto.TodoResponse;
import xroigmartin.test_ia_develop.infrastructure.web.dto.UpdateTodoRequest;
import xroigmartin.test_ia_develop.infrastructure.web.mapper.TodoWebMapper;

import java.util.List;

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
    public List<TodoResponse> getAll() {
        return getAllTodosUseCase.execute().stream()
                .map(TodoWebMapper::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public TodoResponse getById(@PathVariable String id) {
        return TodoWebMapper.toResponse(getTodoByIdUseCase.execute(TodoId.of(id)));
    }

    @PostMapping
    public ResponseEntity<TodoResponse> create(@Valid @RequestBody CreateTodoRequest request) {
        var todo = createTodoUseCase.execute(TodoWebMapper.toCreateCommand(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(TodoWebMapper.toResponse(todo));
    }

    @PutMapping("/{id}")
    public TodoResponse update(@PathVariable String id, @Valid @RequestBody UpdateTodoRequest request) {
        var command = TodoWebMapper.toUpdateCommand(TodoId.of(id), request);
        return TodoWebMapper.toResponse(updateTodoUseCase.execute(command));
    }

    @PatchMapping("/{id}/complete")
    public TodoResponse complete(@PathVariable String id) {
        return TodoWebMapper.toResponse(completeTodoUseCase.execute(TodoId.of(id)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        deleteTodoUseCase.execute(TodoId.of(id));
        return ResponseEntity.noContent().build();
    }
}
