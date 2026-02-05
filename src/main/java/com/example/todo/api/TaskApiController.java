package com.example.todo.api;

import com.example.todo.entity.Todo;
import com.example.todo.entity.TodoStatus;
import com.example.todo.security.CustomUserPrincipal;
import com.example.todo.service.TaskAsyncService;
import com.example.todo.urgency.UrgencyEvaluator;
import com.example.todo.urgency.UrgencyResult;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tasks")
public class TaskApiController {
  private final TaskAsyncService taskAsyncService;
  private final UrgencyEvaluator urgencyEvaluator;
  private final Executor taskExecutor;

  public TaskApiController(
      TaskAsyncService taskAsyncService,
      UrgencyEvaluator urgencyEvaluator,
      @Qualifier("taskExecutor") Executor taskExecutor) {
    this.taskAsyncService = taskAsyncService;
    this.urgencyEvaluator = urgencyEvaluator;
    this.taskExecutor = taskExecutor;
  }

  @GetMapping
  public ResponseEntity<ApiResponse<List<TaskResponse>>> listTasks(
      @RequestParam(name = "keyword", required = false) String keyword,
      @RequestParam(name = "creator", required = false) String creator,
      @RequestParam(name = "categoryId", required = false) Long categoryId,
      @RequestParam(name = "sort", required = false, defaultValue = "createdAt") String sort,
      @RequestParam(name = "direction", required = false, defaultValue = "desc") String direction,
      @RequestParam(name = "timeoutMs", required = false, defaultValue = "2000") long timeoutMs,
      @AuthenticationPrincipal CustomUserPrincipal principal,
      Authentication authentication) {
    Long scopeUserId = resolveScopeUserId(principal, authentication);
    CompletableFuture<List<Todo>> todosFuture = taskAsyncService.fetchTodosAsync(
        scopeUserId, keyword, creator, categoryId, sort, direction);
    CompletableFuture<List<TaskResponse>> responseFuture = todosFuture.thenApplyAsync(todos ->
        todos.stream().map(this::toTaskResponse).collect(Collectors.toList()), taskExecutor);
    try {
      List<TaskResponse> responses = responseFuture.get(timeoutMs, TimeUnit.MILLISECONDS);
      return ResponseEntity.ok(ApiResponse.success("ok", responses));
    } catch (TimeoutException ex) {
      return ResponseEntity.status(408).body(ApiResponse.failure("timeout"));
    } catch (Exception ex) {
      return ResponseEntity.internalServerError().body(ApiResponse.failure("failed"));
    }
  }

  private TaskResponse toTaskResponse(Todo todo) {
    TaskResponse response = new TaskResponse();
    response.setId(String.valueOf(todo.getId()));
    response.setTitle(todo.getTitle());
    String dueDate = todo.getDeadline() == null ? null : todo.getDeadline().toString();
    response.setDueDate(dueDate);
    boolean completed = todo.getStatus() == TodoStatus.COMPLETE;
    response.setCompleted(completed);
    UrgencyResult urgency = urgencyEvaluator.evaluate(dueDate);
    response.setUrgency(urgency.getUrgency().name());
    response.setToken(urgency.getToken());
    response.setLabel(urgency.getLabel());
    response.setRemainingSeconds(urgency.getRemainingSeconds());
    response.setTokenSuffix(completed ? "muted" : null);
    return response;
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
