package com.example.todo.calendar;

import com.example.todo.entity.Todo;
import com.example.todo.repository.TodoMapper;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CalendarEventService {
  private static final int PALETTE_SIZE = 12;
  private final TodoMapper todoMapper;

  public CalendarEventService(TodoMapper todoMapper) {
    this.todoMapper = todoMapper;
  }

  @Transactional(readOnly = true)
  public List<CalendarEventResponse> findEvents(Long userId, LocalDate fromDate, LocalDate toDate) {
    List<Todo> todos = todoMapper.findTodosWithDeadlineRange(userId, fromDate, toDate);
    List<CalendarEventResponse> responses = new ArrayList<>(todos.size());
    for (Todo todo : todos) {
      if (todo.getDeadline() == null) {
        continue;
      }
      String assigneeId = resolveAssigneeId(todo);
      String colorKey = resolveColorKey(todo, assigneeId);
      CalendarEventResponse response = new CalendarEventResponse(
          String.valueOf(todo.getId()),
          todo.getTitle(),
          todo.getDeadline().toString(),
          assigneeId,
          colorKey,
          null,
          null);
      responses.add(response);
    }
    return responses;
  }

  private String resolveColorKey(Todo todo, String assigneeId) {
    if (todo.getCalendarColor() != null && !todo.getCalendarColor().isBlank()) {
      CalendarColor color = CalendarColor.fromKey(todo.getCalendarColor());
      if (color != null) {
        return "pick:" + color.getKey();
      }
    }
    int colorIndex = Math.floorMod(assigneeId.hashCode(), PALETTE_SIZE);
    return "assignee:" + assigneeId + ":c" + colorIndex;
  }

  private String resolveAssigneeId(Todo todo) {
    if (todo.getCreator() != null && !todo.getCreator().isBlank()) {
      return "creator-" + todo.getCreator();
    }
    if (todo.getUserId() != null) {
      return "u-" + todo.getUserId();
    }
    return "unknown";
  }
}
