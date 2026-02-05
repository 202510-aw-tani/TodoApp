package com.example.todo.api;

import com.example.todo.entity.Todo;
import com.example.todo.entity.TodoPriority;
import com.example.todo.entity.TodoStatus;
import com.example.todo.entity.RepeatType;
import com.example.todo.exception.TodoNotFoundException;
import com.example.todo.security.CustomUserPrincipal;
import com.example.todo.service.AsyncMailService;
import com.example.todo.service.AsyncTaskFacade;
import com.example.todo.service.TodoService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.concurrent.TimeoutException;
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
  private final AsyncMailService asyncMailService;
  private final AsyncTaskFacade asyncTaskFacade;

  public TodoApiController(
      TodoService todoService,
      AsyncMailService asyncMailService,
      AsyncTaskFacade asyncTaskFacade) {
    this.todoService = todoService;
    this.asyncMailService = asyncMailService;
    this.asyncTaskFacade = asyncTaskFacade;
  }

  @GetMapping
  public ResponseEntity<ApiResponse<List<Todo>>> list(
      @RequestParam(name = "keyword", required = false) String keyword,
      @RequestParam(name = "creator", required = false) String creator,
      @RequestParam(name = "categoryId", required = false) Long categoryId,
      @RequestParam(name = "sort", required = false, defaultValue = "createdAt") String sort,
      @RequestParam(name = "direction", required = false, defaultValue = "desc") String direction,
      @AuthenticationPrincipal CustomUserPrincipal principal,
      Authentication authentication) {
    Long scopeUserId = resolveScopeUserId(principal, authentication);
    List<Todo> todos = todoService.findTodos(scopeUserId, keyword, creator, categoryId, sort, direction);
    return ResponseEntity.ok(ApiResponse.success("ok", todos));
  }

  @GetMapping("/{id}")
  public ResponseEntity<ApiResponse<Todo>> findById(
      @PathVariable("id") Long id,
      @AuthenticationPrincipal CustomUserPrincipal principal,
      Authentication authentication) {
    Long scopeUserId = resolveScopeUserId(principal, authentication);
    Todo todo = todoService.findById(id, scopeUserId)
        .orElseThrow(() -> new TodoNotFoundException("Todo not found: " + id));
    return ResponseEntity.ok(ApiResponse.success("ok", todo));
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
    Todo existing = todoService.findById(id, scopeUserId)
        .orElseThrow(() -> new TodoNotFoundException("Todo not found: " + id));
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
    Todo existing = todoService.findById(id, scopeUserId)
        .orElseThrow(() -> new TodoNotFoundException("Todo not found: " + id));
    todoService.deleteById(existing.getId(), scopeUserId);
    return ResponseEntity.noContent().build();
  }


  @GetMapping("/async/report")
  public ResponseEntity<ApiResponse<String>> generateReport(
      @RequestParam(name = "timeoutMs", required = false, defaultValue = "2000") long timeoutMs,
      @AuthenticationPrincipal CustomUserPrincipal principal) {
    Long userId = requireUserId(principal);
    try {
      String report = asyncTaskFacade.generateReportWithTimeout(userId, timeoutMs);
      return ResponseEntity.ok(ApiResponse.success("ok", report));
    } catch (TimeoutException ex) {
      return ResponseEntity.status(408).body(ApiResponse.failure("timeout"));
    } catch (IllegalStateException ex) {
      return ResponseEntity.internalServerError().body(ApiResponse.failure("failed"));
    }
  }

  @PostMapping("/async/email")
  public ResponseEntity<ApiResponse<String>> sendEmail(
      @RequestParam("todoId") Long todoId,
      @RequestParam("to") String to,
      @AuthenticationPrincipal CustomUserPrincipal principal,
      Authentication authentication) {
    Long scopeUserId = resolveScopeUserId(principal, authentication);
    Todo existing = todoService.findById(todoId, scopeUserId)
        .orElseThrow(() -> new TodoNotFoundException("Todo not found: " + todoId));
    asyncMailService.sendTodoNotification(existing.getId(), to);
    return ResponseEntity.accepted().body(ApiResponse.success("accepted", "queued"));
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
    todo.setRepeatType(parseRepeatType(request.getRepeatType()));
    todo.setRepeatInterval(request.getRepeatInterval());
    todo.setRepeatDaysOfWeek(request.getRepeatDaysOfWeek());
    todo.setRepeatEndDate(request.getRepeatEndDate());
    return todo;
  }

  private RepeatType parseRepeatType(String value) {
    if (!StringUtils.hasText(value)) {
      return RepeatType.NONE;
    }
    try {
      return RepeatType.valueOf(value);
    } catch (IllegalArgumentException ex) {
      return RepeatType.NONE;
    }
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
