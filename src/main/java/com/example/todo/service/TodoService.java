package com.example.todo.service;

import com.example.todo.entity.Todo;
import com.example.todo.entity.TodoPriority;
import com.example.todo.entity.TodoStatus;
import com.example.todo.repository.TodoMapper;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class TodoService {
  private final TodoMapper todoMapper;

  public TodoService(TodoMapper todoMapper) {
    this.todoMapper = todoMapper;
  }

  public List<Todo> findTodos(String keyword, Long categoryId, String sortField, String direction) {
    String sortColumn = resolveSortField(sortField);
    String sortDirection = resolveDirection(direction);
    String safeKeyword = StringUtils.hasText(keyword) ? keyword : null;
    return todoMapper.findTodos(safeKeyword, categoryId, sortColumn, sortDirection);
  }

  public Page<Todo> findTodosPaged(
      String keyword,
      Long categoryId,
      String sortField,
      String direction,
      int page,
      int size) {
    String sortColumn = resolveSortField(sortField);
    String sortDirection = resolveDirection(direction);
    String safeKeyword = StringUtils.hasText(keyword) ? keyword : null;
    int safePage = Math.max(page, 1);
    int safeSize = Math.max(size, 1);
    int offset = (safePage - 1) * safeSize;
    Pageable pageable = PageRequest.of(safePage - 1, safeSize);
    long total = todoMapper.countByTitle(safeKeyword, categoryId);
    List<Todo> content = total == 0
        ? List.of()
        : todoMapper.findTodosPaged(safeKeyword, categoryId, sortColumn, sortDirection, safeSize, offset);
    return new PageImpl<>(content, pageable, total);
  }

  public Optional<Todo> findById(Long id) {
    return Optional.ofNullable(todoMapper.findById(id));
  }

  public Todo save(Todo todo) {
    if (todo.getId() == null) {
      if (todo.getStatus() == null) {
        todo.setStatus(TodoStatus.IN_PROGRESS);
      }
      if (todo.getPriority() == null) {
        todo.setPriority(TodoPriority.LOW);
      }
      todoMapper.insert(todo);
      return todo;
    }
    if (todo.getPriority() == null) {
      Todo existing = todoMapper.findById(todo.getId());
      if (existing != null && existing.getPriority() != null) {
        todo.setPriority(existing.getPriority());
      } else {
        todo.setPriority(TodoPriority.LOW);
      }
    }
    todoMapper.update(todo);
    return todoMapper.findById(todo.getId());
  }

  public void deleteById(Long id) {
    todoMapper.deleteById(id);
  }

  public void deleteByIds(List<Long> ids) {
    if (ids == null || ids.isEmpty()) {
      return;
    }
    todoMapper.deleteByIds(ids);
  }

  public void cycleStatus(Long id) {
    Todo todo = todoMapper.findById(id);
    if (todo == null) {
      return;
    }
    TodoStatus next = nextStatus(todo.getStatus());
    todoMapper.updateStatus(id, next);
  }

  private TodoStatus nextStatus(TodoStatus status) {
    if (status == null) {
      return TodoStatus.IN_PROGRESS;
    }
    return switch (status) {
      case IN_PROGRESS -> TodoStatus.COMPLETE;
      case COMPLETE -> TodoStatus.HOLD;
      case HOLD -> TodoStatus.IN_PROGRESS;
    };
  }

  private String resolveDirection(String direction) {
    if ("asc".equalsIgnoreCase(direction)) {
      return "ASC";
    }
    return "DESC";
  }

  private String resolveSortField(String sortField) {
    if ("title".equalsIgnoreCase(sortField)) {
      return "title";
    }
    if ("creator".equalsIgnoreCase(sortField)) {
      return "creator";
    }
    if ("status".equalsIgnoreCase(sortField)) {
      return "status";
    }
    if ("priority".equalsIgnoreCase(sortField)) {
      return "priority";
    }
    if ("deadline".equalsIgnoreCase(sortField)) {
      return "deadline";
    }
    if ("createdAt".equalsIgnoreCase(sortField)) {
      return "created_at";
    }
    return "created_at";
  }
}
