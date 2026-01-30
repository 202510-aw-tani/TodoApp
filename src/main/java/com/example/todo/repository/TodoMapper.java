package com.example.todo.repository;

import com.example.todo.entity.Todo;
import com.example.todo.entity.TodoStatus;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface TodoMapper {
  List<Todo> findTodos(
      @Param("keyword") String keyword,
      @Param("categoryId") Long categoryId,
      @Param("sort") String sort,
      @Param("direction") String direction);

  List<Todo> findTodosPaged(
      @Param("keyword") String keyword,
      @Param("categoryId") Long categoryId,
      @Param("sort") String sort,
      @Param("direction") String direction,
      @Param("limit") int limit,
      @Param("offset") int offset);

  long countByTitle(@Param("keyword") String keyword, @Param("categoryId") Long categoryId);

  Todo findById(@Param("id") Long id);

  int insert(Todo todo);

  int update(Todo todo);

  int deleteById(@Param("id") Long id);

  int deleteByIds(@Param("ids") List<Long> ids);

  int updateStatus(@Param("id") Long id, @Param("status") TodoStatus status);
}
