package com.example.todo.repository;

import com.example.todo.entity.TodoAttachment;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface TodoAttachmentMapper {
  int insert(TodoAttachment attachment);

  TodoAttachment findById(@Param("id") Long id);

  List<TodoAttachment> findByTodoId(@Param("todoId") Long todoId);

  int deleteById(@Param("id") Long id);
}
