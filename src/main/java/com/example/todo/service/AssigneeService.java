package com.example.todo.service;

import com.example.todo.entity.Assignee;
import com.example.todo.repository.AssigneeMapper;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class AssigneeService {
  private final AssigneeMapper assigneeMapper;

  public AssigneeService(AssigneeMapper assigneeMapper) {
    this.assigneeMapper = assigneeMapper;
  }

  @Transactional(readOnly = true)
  public List<Assignee> findAll() {
    return assigneeMapper.findAll();
  }

  @Transactional(readOnly = true)
  public Assignee findByName(String name) {
    if (!StringUtils.hasText(name)) {
      return null;
    }
    return assigneeMapper.findByName(name.trim());
  }

  @Transactional
  public Assignee create(String name) {
    Assignee assignee = new Assignee();
    assignee.setName(name.trim());
    assigneeMapper.insert(assignee);
    return assignee;
  }

  @Transactional
  public Assignee update(Long id, String name) {
    Assignee assignee = new Assignee();
    assignee.setId(id);
    assignee.setName(name.trim());
    assigneeMapper.update(assignee);
    return assignee;
  }

  @Transactional
  public void deleteById(Long id) {
    assigneeMapper.deleteById(id);
  }
}
