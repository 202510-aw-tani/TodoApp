package com.example.todo.repository;

import com.example.todo.entity.Assignee;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AssigneeMapper {
  List<Assignee> findAll();

  Assignee findByName(String name);

  int insert(Assignee assignee);

  int update(Assignee assignee);

  int deleteById(Long id);
}
