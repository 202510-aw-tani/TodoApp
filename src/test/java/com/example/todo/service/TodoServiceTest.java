package com.example.todo.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.todo.entity.Todo;
import com.example.todo.entity.TodoPriority;
import com.example.todo.entity.RepeatType;
import com.example.todo.entity.TodoStatus;
import com.example.todo.repository.TodoHistoryMapper;
import com.example.todo.repository.TodoMapper;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TodoServiceTest {
  @Mock
  private TodoMapper todoMapper;

  @Mock
  private TodoHistoryMapper todoHistoryMapper;

  @InjectMocks
  private TodoService todoService;

  @Test
  void findTodosPaged_returnsEmptyWhenNoData() {
    when(todoMapper.countByTitle(eq(1L), eq(null), eq(null), eq(null))).thenReturn(0L);

    var page = todoService.findTodosPaged(1L, null, null, null, "createdAt", "desc", 1, 10);

    assertThat(page.getTotalElements()).isZero();
    assertThat(page.getContent()).isEmpty();
    verify(todoMapper, never()).findTodosPaged(any(), any(), any(), any(), any(), any(), any(Integer.class), any());
  }

  @Test
  void cycleStatus_updatesStatusAndHistory() {
    Todo todo = new Todo();
    todo.setId(10L);
    todo.setUserId(1L);
    todo.setStatus(TodoStatus.IN_PROGRESS);
    todo.setPriority(TodoPriority.LOW);
    todo.setTitle("Test");
    when(todoMapper.findById(10L, 1L)).thenReturn(todo);
    when(todoHistoryMapper.insert(any())).thenReturn(1);

    todoService.cycleStatus(10L, 1L);

    verify(todoMapper).updateStatus(10L, 1L, TodoStatus.COMPLETE);
    verify(todoHistoryMapper).insert(any());
  }

  @Test
  void cycleStatus_createsNextRepeatWhenCompleting() {
    Todo todo = new Todo();
    todo.setId(20L);
    todo.setUserId(1L);
    todo.setStatus(TodoStatus.IN_PROGRESS);
    todo.setPriority(TodoPriority.LOW);
    todo.setTitle("Repeat");
    todo.setDeadline(LocalDate.of(2026, 2, 10));
    todo.setRepeatType(RepeatType.DAILY);
    todo.setRepeatInterval(1);
    when(todoMapper.findById(20L, 1L)).thenReturn(todo);
    when(todoHistoryMapper.insert(any())).thenReturn(1);
    when(todoMapper.insert(any())).thenReturn(1);

    todoService.cycleStatus(20L, 1L);

    ArgumentCaptor<Todo> captor = ArgumentCaptor.forClass(Todo.class);
    verify(todoMapper).insert(captor.capture());
    Todo next = captor.getValue();
    assertThat(next.getDeadline()).isEqualTo(LocalDate.of(2026, 2, 11));
  }

  @Test
  void cycleStatus_doesNotCreateRepeatWhenAlreadyComplete() {
    Todo todo = new Todo();
    todo.setId(30L);
    todo.setUserId(1L);
    todo.setStatus(TodoStatus.COMPLETE);
    todo.setPriority(TodoPriority.LOW);
    todo.setTitle("Done");
    todo.setDeadline(LocalDate.of(2026, 2, 10));
    todo.setRepeatType(RepeatType.DAILY);
    todo.setRepeatInterval(1);
    when(todoMapper.findById(30L, 1L)).thenReturn(todo);
    when(todoHistoryMapper.insert(any())).thenReturn(1);

    todoService.cycleStatus(30L, 1L);

    verify(todoMapper, never()).insert(any());
  }

  @Test
  void save_insert_setsDefaultsAndCreatesHistory() {
    Todo todo = new Todo();
    todo.setUserId(1L);
    todo.setTitle("New");
    when(todoMapper.insert(any())).thenAnswer(invocation -> {
      Todo arg = invocation.getArgument(0);
      arg.setId(100L);
      return 1;
    });
    Todo stored = new Todo();
    stored.setId(100L);
    stored.setUserId(1L);
    stored.setTitle("New");
    stored.setStatus(TodoStatus.IN_PROGRESS);
    stored.setPriority(TodoPriority.LOW);
    when(todoMapper.findById(100L, 1L)).thenReturn(stored);
    when(todoHistoryMapper.insert(any())).thenReturn(1);

    Todo result = todoService.save(todo);

    assertThat(result.getId()).isEqualTo(100L);
    verify(todoMapper).insert(any());
    verify(todoHistoryMapper).insert(any());
  }
}
