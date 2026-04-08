package xroigmartin.test_ia_develop.infrastructure.web.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import xroigmartin.test_ia_develop.domain.model.Todo;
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
    private final GetAllTodosUseCase getAllTodosUseCase;
    private final UpdateTodoUseCase updateTodoUseCase;
    private final CompleteTodoUseCase completeTodoUseCase;
    private final DeleteTodoUseCase deleteTodoUseCase;
    private final TodoWebMapper webMapper;

    public TodoController(CreateTodoUseCase createTodoUseCase,
                          GetTodoByIdUseCase getTodoByIdUseCase,
                          GetAllTodosUseCase getAllTodosUseCase,
                          UpdateTodoUseCase updateTodoUseCase,
                          CompleteTodoUseCase completeTodoUseCase,
                          DeleteTodoUseCase deleteTodoUseCase,
                          TodoWebMapper webMapper) {
        this.createTodoUseCase = createTodoUseCase;
        this.getTodoByIdUseCase = getTodoByIdUseCase;
        this.getAllTodosUseCase = getAllTodosUseCase;
        this.updateTodoUseCase = updateTodoUseCase;
        this.completeTodoUseCase = completeTodoUseCase;
        this.deleteTodoUseCase = deleteTodoUseCase;
        this.webMapper = webMapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TodoResponse createTodo(@Valid @RequestBody CreateTodoRequest request) {
        Todo todo = createTodoUseCase.createTodo(request.title(), request.description());
        return webMapper.toResponse(todo);
    }

    @GetMapping
    public Page<TodoResponse> getAllTodos(
            @RequestParam(required = false) Boolean completed,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return getAllTodosUseCase.getAllTodos(completed, PageRequest.of(page, size))
                .map(webMapper::toResponse);
    }

    @GetMapping("/{id}")
    public TodoResponse getTodoById(@PathVariable Long id) {
        return webMapper.toResponse(getTodoByIdUseCase.getTodoById(id));
    }

    @PutMapping("/{id}")
    public TodoResponse updateTodo(@PathVariable Long id,
                                   @Valid @RequestBody UpdateTodoRequest request) {
        Todo todo = updateTodoUseCase.updateTodo(id, request.title(), request.description());
        return webMapper.toResponse(todo);
    }

    @PatchMapping("/{id}/complete")
    public TodoResponse completeTodo(@PathVariable Long id) {
        return webMapper.toResponse(completeTodoUseCase.completeTodo(id));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTodo(@PathVariable Long id) {
        deleteTodoUseCase.deleteTodo(id);
    }
}
