package com.example.todo.service;

import com.example.todo.entity.Todo;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class TaskAsyncService {
  private final TodoService todoService;

  public TaskAsyncService(TodoService todoService) {
    this.todoService = todoService;
  }

  @Async("taskExecutor")
  public CompletableFuture<List<Todo>> fetchTodosAsync(
      Long userId,
      String keyword,
      String creator,
      Long categoryId,
      String sort,
      String direction) {
    List<Todo> todos = todoService.findTodos(userId, keyword, creator, categoryId, sort, direction);
    return CompletableFuture.completedFuture(todos);
  }
}
