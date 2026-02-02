package com.example.todo.api;

import com.example.todo.entity.Todo;
import com.example.todo.entity.TodoPriority;
import com.example.todo.entity.TodoStatus;
import com.example.todo.security.CustomUserPrincipal;
import com.example.todo.service.TodoService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/todos")
public class TodoApiController {
  private final TodoService todoService;

  public TodoApiController(TodoService todoService) {
    this.todoService = todoService;
  }

  @GetMapping
  public ResponseEntity<ApiResponse<List<Todo>>> list(
      @RequestParam(name = "keyword", required = false) String keyword,
      @RequestParam(name = "categoryId", required = false) Long categoryId,
      @RequestParam(name = "sort", required = false, defaultValue = "createdAt") String sort,
      @RequestParam(name = "direction", required = false, defaultValue = "desc") String direction,
      @AuthenticationPrincipal CustomUserPrincipal principal,
      Authentication authentication) {
    Long scopeUserId = resolveScopeUserId(principal, authentication);
    List<Todo> todos = todoService.findTodos(scopeUserId, keyword, categoryId, sort, direction);
    return ResponseEntity.ok(ApiResponse.success("ok", todos));
  }

  @GetMapping("/{id}")
  public ResponseEntity<ApiResponse<Todo>> findById(
      @PathVariable("id") Long id,
      @AuthenticationPrincipal CustomUserPrincipal principal,
      Authentication authentication) {
    Long scopeUserId = resolveScopeUserId(principal, authentication);
    return todoService.findById(id, scopeUserId)
        .map(todo -> ResponseEntity.ok(ApiResponse.success("ok", todo)))
        .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(ApiResponse.failure("not found")));
  }

  @PostMapping
  public ResponseEntity<ApiResponse<Todo>> create(
      @Valid @RequestBody TodoRequest request,
      BindingResult bindingResult,
      @AuthenticationPrincipal CustomUserPrincipal principal) {
    if (bindingResult.hasErrors()) {
      return ResponseEntity.badRequest().body(ApiResponse.failure("validation error"));
    }
    Long userId = requireUserId(principal);
    Todo todo = toEntity(request);
    todo.setUserId(userId);
    Todo saved = todoService.save(todo);
    return ResponseEntity.created(URI.create("/api/todos/" + saved.getId()))
        .body(ApiResponse.success("created", saved));
  }

  @PutMapping("/{id}")
  public ResponseEntity<ApiResponse<Todo>> update(
      @PathVariable("id") Long id,
      @Valid @RequestBody TodoRequest request,
      BindingResult bindingResult,
      @AuthenticationPrincipal CustomUserPrincipal principal,
      Authentication authentication) {
    if (bindingResult.hasErrors()) {
      return ResponseEntity.badRequest().body(ApiResponse.failure("validation error"));
    }
    Long scopeUserId = resolveScopeUserId(principal, authentication);
    Todo existing = todoService.findById(id, scopeUserId).orElse(null);
    if (existing == null) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.failure("not found"));
    }
    Todo todo = toEntity(request);
    todo.setId(id);
    todo.setUserId(existing.getUserId());
    Todo saved = todoService.save(todo);
    return ResponseEntity.ok(ApiResponse.success("updated", saved));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<ApiResponse<Void>> delete(
      @PathVariable("id") Long id,
      @AuthenticationPrincipal CustomUserPrincipal principal,
      Authentication authentication) {
    Long scopeUserId = resolveScopeUserId(principal, authentication);
    if (todoService.findById(id, scopeUserId).isEmpty()) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.failure("not found"));
    }
    todoService.deleteById(id, scopeUserId);
    return ResponseEntity.noContent().build();
  }

  private Todo toEntity(TodoRequest request) {
    Todo todo = new Todo();
    todo.setCreator(request.getCreator());
    todo.setTitle(request.getTitle());
    todo.setDetail(request.getDetail());
    if (StringUtils.hasText(request.getPriority())) {
      todo.setPriority(TodoPriority.from(request.getPriority()));
    }
    if (StringUtils.hasText(request.getStatus())) {
      todo.setStatus(TodoStatus.valueOf(request.getStatus()));
    }
    todo.setCategoryId(request.getCategoryId());
    todo.setDeadline(request.getDeadline());
    return todo;
  }

  private Long resolveScopeUserId(CustomUserPrincipal principal, Authentication authentication) {
    if (isAdmin(authentication)) {
      return null;
    }
    return requireUserId(principal);
  }

  private boolean isAdmin(Authentication authentication) {
    if (authentication == null) {
      return false;
    }
    return authentication.getAuthorities().stream()
        .anyMatch(auth -> "ROLE_ADMIN".equals(auth.getAuthority()));
  }

  private Long requireUserId(CustomUserPrincipal principal) {
    if (principal == null || principal.getId() == null) {
      throw new ApiUnauthorizedException();
    }
    return principal.getId();
  }
}