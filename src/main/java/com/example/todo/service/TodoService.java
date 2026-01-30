package com.example.todo.service;

import com.example.todo.entity.Todo;
import com.example.todo.repository.TodoRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class TodoService {
  private final TodoRepository todoRepository;

  public TodoService(TodoRepository todoRepository) {
    this.todoRepository = todoRepository;
  }

  public List<Todo> findTodos(String keyword, String sortField, String direction) {
    Sort sort = Sort.by(resolveDirection(direction), resolveSortField(sortField));
    if (StringUtils.hasText(keyword)) {
      return todoRepository.findByTitleContainingIgnoreCaseOrCreatorContainingIgnoreCase(
          keyword, keyword, sort);
    }
    return todoRepository.findAll(sort);
  }

  public Optional<Todo> findById(Long id) {
    return todoRepository.findById(id);
  }

  public Todo save(Todo todo) {
    if (todo.getId() != null) {
      todoRepository.findById(todo.getId()).ifPresent(existing -> {
        todo.setCreatedAt(existing.getCreatedAt());
      });
    }
    return todoRepository.save(todo);
  }

  public void deleteById(Long id) {
    todoRepository.deleteById(id);
  }

  private Sort.Direction resolveDirection(String direction) {
    if ("asc".equalsIgnoreCase(direction)) {
      return Sort.Direction.ASC;
    }
    return Sort.Direction.DESC;
  }

  private String resolveSortField(String sortField) {
    if ("title".equalsIgnoreCase(sortField)) {
      return "title";
    }
    if ("creator".equalsIgnoreCase(sortField)) {
      return "creator";
    }
    if ("createdAt".equalsIgnoreCase(sortField)) {
      return "createdAt";
    }
    return "createdAt";
  }
}
