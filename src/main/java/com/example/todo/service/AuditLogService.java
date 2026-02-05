package com.example.todo.service;

import com.example.todo.entity.AuditLog;
import com.example.todo.repository.AuditLogMapper;
import java.util.List;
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
  public void record(AuditLog log) {
    int inserted = auditLogMapper.insert(log);
    if (inserted != 1) {
      throw new IllegalStateException("Failed to insert audit log.");
    }
  }

  @Transactional(readOnly = true)
  public List<AuditLog> search(String action, String entityType, Long userId, int page, int size) {
    int safePage = Math.max(page, 1);
    int safeSize = Math.max(size, 1);
    int offset = (safePage - 1) * safeSize;
    return auditLogMapper.search(action, entityType, userId, safeSize, offset);
  }
}
