package com.example.todo.service;

import com.example.todo.audit.Auditable;
import com.example.todo.entity.Todo;
import com.example.todo.entity.TodoHistory;
import com.example.todo.entity.TodoPriority;
import com.example.todo.entity.RepeatType;
import com.example.todo.entity.TodoStatus;
import com.example.todo.repository.TodoHistoryMapper;
import com.example.todo.repository.TodoMapper;
import com.example.todo.repeat.RepeatCalculator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.time.DayOfWeek;
import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@Transactional(rollbackFor = Exception.class)
public class TodoService {
  private final TodoMapper todoMapper;
  private final TodoHistoryMapper todoHistoryMapper;

  public TodoService(
      TodoMapper todoMapper,
      TodoHistoryMapper todoHistoryMapper) {
    this.todoMapper = todoMapper;
    this.todoHistoryMapper = todoHistoryMapper;
  }

  @Transactional(readOnly = true)
  public List<Todo> findTodos(
      Long userId,
      String keyword,
      String creator,
      Long categoryId,
      String sortField,
      String direction) {
    String sortColumn = resolveSortField(sortField);
    String sortDirection = resolveDirection(direction);
    String safeKeyword = StringUtils.hasText(keyword) ? keyword : null;
    String safeCreator = StringUtils.hasText(creator) ? creator : null;
    return todoMapper.findTodos(userId, safeKeyword, safeCreator, categoryId, sortColumn, sortDirection);
  }

  @Transactional(readOnly = true)
  public Page<Todo> findTodosPaged(
      Long userId,
      String keyword,
      String creator,
      Long categoryId,
      String sortField,
      String direction,
      int page,
      int size) {
    String sortColumn = resolveSortField(sortField);
    String sortDirection = resolveDirection(direction);
    String safeKeyword = StringUtils.hasText(keyword) ? keyword : null;
    String safeCreator = StringUtils.hasText(creator) ? creator : null;
    int safePage = Math.max(page, 1);
    int safeSize = Math.max(size, 1);
    int offset = (safePage - 1) * safeSize;
    Pageable pageable = PageRequest.of(safePage - 1, safeSize);
    long total = todoMapper.countByTitle(userId, safeKeyword, safeCreator, categoryId);
    List<Todo> content = total == 0
        ? List.of()
        : todoMapper.findTodosPaged(
            userId, safeKeyword, safeCreator, categoryId, sortColumn, sortDirection, safeSize, offset);
    return new PageImpl<>(content, pageable, total);
  }

  @Transactional(readOnly = true)
  public Optional<Todo> findById(Long id, Long userId) {
    return Optional.ofNullable(todoMapper.findById(id, userId));
  }

  @Auditable(action = "TODO_SAVE", entityType = "TODO")
  public Todo save(Todo todo) {
    normalizeRepeat(todo);
    if (todo.getId() == null) {
      if (todo.getStatus() == null) {
        todo.setStatus(TodoStatus.IN_PROGRESS);
      }
      if (todo.getPriority() == null) {
        todo.setPriority(TodoPriority.LOW);
      }
      todoMapper.insert(todo);
      Todo saved = todoMapper.findById(todo.getId(), todo.getUserId());
      if (saved != null) {
        insertHistory(saved, "CREATED");
        return saved;
      }
      insertHistory(todo, "CREATED");
      return todo;
    }
    if (todo.getPriority() == null) {
      Todo existing = todoMapper.findById(todo.getId(), todo.getUserId());
      if (existing != null && existing.getPriority() != null) {
        todo.setPriority(existing.getPriority());
      } else {
        todo.setPriority(TodoPriority.LOW);
      }
    }
    todoMapper.update(todo);
    Todo updated = todoMapper.findById(todo.getId(), todo.getUserId());
    if (updated != null) {
      insertHistory(updated, "UPDATED");
      return updated;
    }
    insertHistory(todo, "UPDATED");
    return todo;
  }

  @Auditable(action = "TODO_DELETE", entityType = "TODO")
  public void deleteById(Long id, Long userId) {
    Todo existing = todoMapper.findById(id, userId);
    if (existing != null) {
      insertHistory(existing, "DELETED");
    }
    todoMapper.deleteById(id, userId);
  }

  @Auditable(action = "TODO_BULK_DELETE", entityType = "TODO")
  public void deleteByIds(List<Long> ids, Long userId) {
    if (ids == null || ids.isEmpty()) {
      return;
    }
    for (Long id : ids) {
      Todo existing = todoMapper.findById(id, userId);
      if (existing != null) {
        insertHistory(existing, "DELETED");
      }
    }
    todoMapper.deleteByIds(ids, userId);
  }

  @Auditable(action = "TODO_STATUS_CYCLE", entityType = "TODO")
  public void cycleStatus(Long id, Long userId) {
    Todo todo = todoMapper.findById(id, userId);
    if (todo == null) {
      return;
    }
    TodoStatus next = nextStatus(todo.getStatus());
    if (todo.getStatus() != TodoStatus.COMPLETE && next == TodoStatus.COMPLETE) {
      todoMapper.updateStatus(id, userId, next);
      todo.setStatus(next);
      insertHistory(todo, "STATUS_CHANGED");
      createNextRepeat(todo);
      return;
    }
    todoMapper.updateStatus(id, userId, next);
    todo.setStatus(next);
    insertHistory(todo, "STATUS_CHANGED");
  }

  @Auditable(action = "TODO_PRIORITY_CYCLE", entityType = "TODO")
  public void cyclePriority(Long id, Long userId) {
    Todo todo = todoMapper.findById(id, userId);
    if (todo == null) {
      return;
    }
    TodoPriority next = nextPriority(todo.getPriority());
    todoMapper.updatePriority(id, userId, next);
    todo.setPriority(next);
    insertHistory(todo, "PRIORITY_CHANGED");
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

  private TodoPriority nextPriority(TodoPriority priority) {
    if (priority == null) {
      return TodoPriority.HIGH;
    }
    return switch (priority) {
      case HIGH -> TodoPriority.MEDIUM;
      case MEDIUM -> TodoPriority.LOW;
      case LOW -> TodoPriority.HIGH;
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
    if ("category".equalsIgnoreCase(sortField)) {
      return "category_name";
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

  private void insertHistory(Todo todo, String action) {
    TodoHistory history = new TodoHistory();
    history.setTodoId(todo.getId());
    history.setUserId(todo.getUserId());
    history.setAction(action);
    history.setTitle(todo.getTitle());
    history.setStatus(todo.getStatus());
    history.setPriority(todo.getPriority());
    int inserted = todoHistoryMapper.insert(history);
    if (inserted != 1) {
      throw new IllegalStateException("Failed to insert todo history for action: " + action);
    }
  }

  private void normalizeRepeat(Todo todo) {
    if (todo.getRepeatType() == null) {
      todo.setRepeatType(RepeatType.NONE);
    }
    if (todo.getRepeatInterval() == null || todo.getRepeatInterval() < 1) {
      todo.setRepeatInterval(1);
    }
    if (todo.getDeadline() == null) {
      todo.setRepeatType(RepeatType.NONE);
    }
    if (todo.getRepeatType() != RepeatType.WEEKLY) {
      todo.setRepeatDaysOfWeek(null);
    }
    if (todo.getRepeatType() == RepeatType.NONE) {
      todo.setRepeatEndDate(null);
    }
  }

  private void createNextRepeat(Todo todo) {
    if (todo.getDeadline() == null) {
      return;
    }
    RepeatType repeatType = todo.getRepeatType() == null ? RepeatType.NONE : todo.getRepeatType();
    if (repeatType == RepeatType.NONE) {
      return;
    }
    Set<DayOfWeek> days = RepeatCalculator.parseDays(todo.getRepeatDaysOfWeek());
    LocalDate nextDate = RepeatCalculator.nextDate(
        todo.getDeadline(),
        repeatType,
        todo.getRepeatInterval(),
        days,
        todo.getRepeatEndDate());
    if (nextDate == null) {
      return;
    }
    Todo next = new Todo();
    next.setUserId(todo.getUserId());
    next.setCreator(todo.getCreator());
    next.setTitle(todo.getTitle());
    next.setDetail(todo.getDetail());
    next.setStatus(TodoStatus.IN_PROGRESS);
    next.setPriority(todo.getPriority());
    next.setCategoryId(todo.getCategoryId());
    next.setCalendarColor(todo.getCalendarColor());
    next.setRepeatType(todo.getRepeatType());
    next.setRepeatInterval(todo.getRepeatInterval());
    next.setRepeatDaysOfWeek(todo.getRepeatDaysOfWeek());
    next.setRepeatEndDate(todo.getRepeatEndDate());
    next.setDeadline(nextDate);
    todoMapper.insert(next);
    insertHistory(next, "CREATED");
  }
}
