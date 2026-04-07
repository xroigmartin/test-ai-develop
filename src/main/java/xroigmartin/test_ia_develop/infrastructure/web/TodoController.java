package xroigmartin.test_ia_develop.infrastructure.web;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import xroigmartin.test_ia_develop.domain.port.in.*;
import xroigmartin.test_ia_develop.infrastructure.web.dto.CreateTodoRequest;
import xroigmartin.test_ia_develop.infrastructure.web.dto.TodoResponse;
import xroigmartin.test_ia_develop.infrastructure.web.dto.UpdateTodoRequest;
import xroigmartin.test_ia_develop.infrastructure.web.mapper.TodoWebMapper;

@RestController
@RequestMapping("/api/todos")
public class TodoController {

    private final CreateTodoUseCase createTodoUseCase;
    private final GetTodoByIdUseCase getTodoByIdUseCase;
    private final ListTodosUseCase listTodosUseCase;
    private final UpdateTodoUseCase updateTodoUseCase;
    private final CompleteTodoUseCase completeTodoUseCase;
    private final DeleteTodoUseCase deleteTodoUseCase;

    public TodoController(CreateTodoUseCase createTodoUseCase,
                          GetTodoByIdUseCase getTodoByIdUseCase,
                          ListTodosUseCase listTodosUseCase,
                          UpdateTodoUseCase updateTodoUseCase,
                          CompleteTodoUseCase completeTodoUseCase,
                          DeleteTodoUseCase deleteTodoUseCase) {
        this.createTodoUseCase = createTodoUseCase;
        this.getTodoByIdUseCase = getTodoByIdUseCase;
        this.listTodosUseCase = listTodosUseCase;
        this.updateTodoUseCase = updateTodoUseCase;
        this.completeTodoUseCase = completeTodoUseCase;
        this.deleteTodoUseCase = deleteTodoUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TodoResponse create(@Valid @RequestBody CreateTodoRequest request) {
        var todo = createTodoUseCase.create(request.title(), request.description());
        return TodoWebMapper.toResponse(todo);
    }

    @GetMapping
    public Page<TodoResponse> list(
            @RequestParam(required = false) Boolean completed,
            @PageableDefault(size = 10) Pageable pageable) {
        return listTodosUseCase.list(completed, pageable).map(TodoWebMapper::toResponse);
    }

    @GetMapping("/{id}")
    public TodoResponse getById(@PathVariable Long id) {
        return TodoWebMapper.toResponse(getTodoByIdUseCase.getById(id));
    }

    @PutMapping("/{id}")
    public TodoResponse update(@PathVariable Long id,
                               @Valid @RequestBody UpdateTodoRequest request) {
        var todo = updateTodoUseCase.update(id, request.title(), request.description());
        return TodoWebMapper.toResponse(todo);
    }

    @PatchMapping("/{id}/complete")
    public TodoResponse complete(@PathVariable Long id) {
        return TodoWebMapper.toResponse(completeTodoUseCase.complete(id));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        deleteTodoUseCase.delete(id);
    }
}
