package xroigmartin.test_ia_develop.infrastructure.web;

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
import xroigmartin.test_ia_develop.domain.port.in.TodoService;
import xroigmartin.test_ia_develop.infrastructure.web.dto.CreateTodoRequest;
import xroigmartin.test_ia_develop.infrastructure.web.dto.TodoResponse;
import xroigmartin.test_ia_develop.infrastructure.web.dto.UpdateTodoRequest;
import xroigmartin.test_ia_develop.infrastructure.web.mapper.TodoWebMapper;

@RestController
@RequestMapping("/todos")
public class TodoController {

    private final TodoService todoService;

    public TodoController(TodoService todoService) {
        this.todoService = todoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TodoResponse create(@RequestBody @Valid CreateTodoRequest request) {
        var todo = todoService.create(request.title(), request.description());
        return TodoWebMapper.toResponse(todo);
    }

    @GetMapping
    public Page<TodoResponse> findAll(
            @PageableDefault(size = 10) Pageable pageable,
            @RequestParam(required = false) Boolean completed) {
        return todoService.findAll(pageable, completed).map(TodoWebMapper::toResponse);
    }

    @GetMapping("/{id}")
    public TodoResponse findById(@PathVariable Long id) {
        return TodoWebMapper.toResponse(todoService.findById(id));
    }

    @PutMapping("/{id}")
    public TodoResponse update(@PathVariable Long id,
                               @RequestBody @Valid UpdateTodoRequest request) {
        var todo = todoService.update(id, request.title(), request.description());
        return TodoWebMapper.toResponse(todo);
    }

    @PatchMapping("/{id}/complete")
    public TodoResponse complete(@PathVariable Long id) {
        return TodoWebMapper.toResponse(todoService.complete(id));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        todoService.deleteById(id);
    }
}
