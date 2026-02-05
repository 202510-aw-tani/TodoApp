package com.example.todo.repository;

import com.example.todo.entity.Todo;
import com.example.todo.entity.TodoStatus;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface TodoMapper {
  List<Todo> findTodos(
      @Param("userId") Long userId,
      @Param("keyword") String keyword,
      @Param("creator") String creator,
      @Param("categoryId") Long categoryId,
      @Param("sort") String sort,
      @Param("direction") String direction);

  List<Todo> findTodosPaged(
      @Param("userId") Long userId,
      @Param("keyword") String keyword,
      @Param("creator") String creator,
      @Param("categoryId") Long categoryId,
      @Param("sort") String sort,
      @Param("direction") String direction,
      @Param("limit") int limit,
      @Param("offset") int offset);

  long countByTitle(
      @Param("userId") Long userId,
      @Param("keyword") String keyword,
      @Param("creator") String creator,
      @Param("categoryId") Long categoryId);

  Todo findById(@Param("id") Long id, @Param("userId") Long userId);

  int insert(Todo todo);

  int update(Todo todo);

  int deleteById(@Param("id") Long id, @Param("userId") Long userId);

  int deleteByIds(@Param("ids") List<Long> ids, @Param("userId") Long userId);

  int updatePriority(
      @Param("id") Long id,
      @Param("userId") Long userId,
      @Param("priority") com.example.todo.entity.TodoPriority priority);

  int updateStatus(
      @Param("id") Long id,
      @Param("userId") Long userId,
      @Param("status") TodoStatus status);

  List<Todo> findTodosWithDeadlineRange(
      @Param("userId") Long userId,
      @Param("fromDate") java.time.LocalDate fromDate,
      @Param("toDate") java.time.LocalDate toDate);
}
