package com.example.todo.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.todo.entity.Todo;
import com.example.todo.entity.TodoPriority;
import com.example.todo.entity.TodoStatus;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.boot.test.autoconfigure.MybatisTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

@MybatisTest
@Sql(scripts = {"classpath:schema.sql", "classpath:data.sql"})
@Transactional
class TodoMapperTest {
  @Autowired
  private TodoMapper todoMapper;

  @Test
  void findById_returnsTodo() {
    Todo todo = todoMapper.findById(1L, 2L);
    assertThat(todo).isNotNull();
    assertThat(todo.getTitle()).isNotBlank();
  }

  @Test
  void updateStatus_updatesRow() {
    int updated = todoMapper.updateStatus(1L, 2L, TodoStatus.COMPLETE);
    assertThat(updated).isEqualTo(1);
    Todo todo = todoMapper.findById(1L, 2L);
    assertThat(todo.getStatus()).isEqualTo(TodoStatus.COMPLETE);
  }

  @Test
  void insert_insertsRow() {
    Todo todo = new Todo();
    todo.setUserId(2L);
    todo.setCreator("Tester");
    todo.setTitle("MyBatis insert");
    todo.setDetail("detail");
    todo.setStatus(TodoStatus.IN_PROGRESS);
    todo.setPriority(TodoPriority.LOW);

    int inserted = todoMapper.insert(todo);

    assertThat(inserted).isEqualTo(1);
    assertThat(todo.getId()).isNotNull();
    Todo stored = todoMapper.findById(todo.getId(), 2L);
    assertThat(stored).isNotNull();
    assertThat(stored.getTitle()).isEqualTo("MyBatis insert");
  }
}
