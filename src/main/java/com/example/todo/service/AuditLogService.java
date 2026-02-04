package com.example.todo.service;

import com.example.todo.entity.AuditLog;
import com.example.todo.repository.AuditLogMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditLogService {
  private final AuditLogMapper auditLogMapper;

  public AuditLogService(AuditLogMapper auditLogMapper) {
    this.auditLogMapper = auditLogMapper;
  }

  @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
  public void record(String action, Long todoId, Long userId, String detail) {
    AuditLog log = new AuditLog();
    log.setAction(action);
    log.setTodoId(todoId);
    log.setUserId(userId);
    log.setDetail(detail);
    int inserted = auditLogMapper.insert(log);
    if (inserted != 1) {
      throw new IllegalStateException("Failed to insert audit log for action: " + action);
    }
  }
}
