package com.example.todo.repository;

import com.example.todo.entity.AuditLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AuditLogMapper {
  int insert(AuditLog log);
}
