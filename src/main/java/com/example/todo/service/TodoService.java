package com.example.todo.service;

import com.example.todo.entity.Todo;
import com.example.todo.entity.TodoStatus;
import com.example.todo.repository.TodoMapper;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class TodoService {
  private final TodoMapper todoMapper;

  public TodoService(TodoMapper todoMapper) {
    this.todoMapper = todoMapper;
  }

  public List<Todo> findTodos(String keyword, String sortField, String direction) {
    String sortColumn = resolveSortField(sortField);
    String sortDirection = resolveDirection(direction);
    if (StringUtils.hasText(keyword)) {
      return todoMapper.findTodos(keyword, sortColumn, sortDirection);
    }
    return todoMapper.findTodos(null, sortColumn, sortDirection);
  }

  public Optional<Todo> findById(Long id) {
    return Optional.ofNullable(todoMapper.findById(id));
  }

  public Todo save(Todo todo) {
    if (todo.getId() == null) {
      if (todo.getStatus() == null) {
        todo.setStatus(TodoStatus.IN_PROGRESS);
      }
      todoMapper.insert(todo);
      return todo;
    }
    todoMapper.update(todo);
    return todoMapper.findById(todo.getId());
  }

  public void deleteById(Long id) {
    todoMapper.deleteById(id);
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
    if ("createdAt".equalsIgnoreCase(sortField)) {
      return "created_at";
    }
    return "created_at";
  }
}
