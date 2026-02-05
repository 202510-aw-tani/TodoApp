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
      int colorIndex = Math.floorMod(assigneeId.hashCode(), PALETTE_SIZE);
      String colorKey = "assignee:" + assigneeId + ":c" + colorIndex;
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

  private String resolveAssigneeId(Todo todo) {
    if (todo.getUserId() != null) {
      return "u-" + todo.getUserId();
    }
    if (todo.getCreator() != null && !todo.getCreator().isBlank()) {
      return "creator-" + todo.getCreator();
    }
    return "unknown";
  }
}
