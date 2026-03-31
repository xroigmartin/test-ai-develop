package xroigmartin.test_ia_develop.infrastructure.web.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import xroigmartin.test_ia_develop.domain.port.in.CompleteTodoUseCase;
import xroigmartin.test_ia_develop.domain.port.in.CreateTodoUseCase;
import xroigmartin.test_ia_develop.domain.port.in.DeleteTodoUseCase;
import xroigmartin.test_ia_develop.domain.port.in.GetAllTodosUseCase;
import xroigmartin.test_ia_develop.domain.port.in.GetTodoByIdUseCase;
import xroigmartin.test_ia_develop.domain.port.in.UpdateTodoUseCase;
import xroigmartin.test_ia_develop.infrastructure.web.dto.CreateTodoRequest;
import xroigmartin.test_ia_develop.infrastructure.web.dto.TodoResponse;
import xroigmartin.test_ia_develop.infrastructure.web.dto.UpdateTodoRequest;
import xroigmartin.test_ia_develop.infrastructure.web.mapper.TodoWebMapper;

@RestController
@RequestMapping("/api/todos")
public class TodoController {

    private final CreateTodoUseCase createTodoUseCase;
    private final GetAllTodosUseCase getAllTodosUseCase;
    private final GetTodoByIdUseCase getTodoByIdUseCase;
    private final UpdateTodoUseCase updateTodoUseCase;
    private final CompleteTodoUseCase completeTodoUseCase;
    private final DeleteTodoUseCase deleteTodoUseCase;

    public TodoController(CreateTodoUseCase createTodoUseCase,
                          GetAllTodosUseCase getAllTodosUseCase,
                          GetTodoByIdUseCase getTodoByIdUseCase,
                          UpdateTodoUseCase updateTodoUseCase,
                          CompleteTodoUseCase completeTodoUseCase,
                          DeleteTodoUseCase deleteTodoUseCase) {
        this.createTodoUseCase = createTodoUseCase;
        this.getAllTodosUseCase = getAllTodosUseCase;
        this.getTodoByIdUseCase = getTodoByIdUseCase;
        this.updateTodoUseCase = updateTodoUseCase;
        this.completeTodoUseCase = completeTodoUseCase;
        this.deleteTodoUseCase = deleteTodoUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TodoResponse create(@Valid @RequestBody CreateTodoRequest request) {
        var todo = createTodoUseCase.createTodo(request.title(), request.description());
        return TodoWebMapper.toResponse(todo);
    }

    @GetMapping
    public Page<TodoResponse> getAll(
            @PageableDefault(size = 10) Pageable pageable,
            @RequestParam(required = false) Boolean completed) {
        return getAllTodosUseCase.getAllTodos(pageable, completed).map(TodoWebMapper::toResponse);
    }

    @GetMapping("/{id}")
    public TodoResponse getById(@PathVariable Long id) {
        return TodoWebMapper.toResponse(getTodoByIdUseCase.getTodoById(id));
    }

    @PutMapping("/{id}")
    public TodoResponse update(@PathVariable Long id,
                               @Valid @RequestBody UpdateTodoRequest request) {
        return TodoWebMapper.toResponse(updateTodoUseCase.updateTodo(id, request.title(), request.description()));
    }

    @PatchMapping("/{id}/complete")
    public TodoResponse complete(@PathVariable Long id) {
        return TodoWebMapper.toResponse(completeTodoUseCase.completeTodo(id));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        deleteTodoUseCase.deleteTodo(id);
    }
}
