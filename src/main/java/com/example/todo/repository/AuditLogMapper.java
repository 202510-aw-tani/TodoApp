package com.example.todo.repository;

import com.example.todo.entity.AuditLog;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface AuditLogMapper {
  int insert(AuditLog log);

  List<AuditLog> search(
      @Param("action") String action,
      @Param("entityType") String entityType,
      @Param("userId") Long userId,
      @Param("limit") int limit,
      @Param("offset") int offset);
}
