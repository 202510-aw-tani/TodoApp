package com.example.todo.audit;

import com.example.todo.entity.AuditLog;
import com.example.todo.security.CustomUserPrincipal;
import com.example.todo.service.AuditLogService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.Optional;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
public class AuditAspect {
  private final AuditLogService auditLogService;
  private final ObjectMapper objectMapper;

  public AuditAspect(AuditLogService auditLogService, ObjectMapper objectMapper) {
    this.auditLogService = auditLogService;
    this.objectMapper = objectMapper;
  }

  @Around("@annotation(com.example.todo.audit.Auditable)")
  public Object aroundAuditable(ProceedingJoinPoint joinPoint) throws Throwable {
    MethodSignature signature = (MethodSignature) joinPoint.getSignature();
    Auditable auditable = signature.getMethod().getAnnotation(Auditable.class);

    String oldValue = toJson(joinPoint.getArgs());
    Object result = joinPoint.proceed();
    String newValue = toJson(result);

    AuditLog log = new AuditLog();
    log.setAction(auditable.action());
    log.setEntityType(auditable.entityType());
    log.setEntityId(extractEntityId(joinPoint.getArgs()));
    log.setUserId(resolveUserId());
    log.setOldValue(oldValue);
    log.setNewValue(newValue);
    log.setIpAddress(resolveIp());

    auditLogService.record(log);
    return result;
  }

  private String toJson(Object value) {
    if (value == null) {
      return null;
    }
    try {
      return objectMapper.writeValueAsString(value);
    } catch (JsonProcessingException ex) {
      return String.valueOf(value);
    }
  }

  private Long resolveUserId() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication == null || authentication.getPrincipal() == null) {
      return null;
    }
    if (authentication.getPrincipal() instanceof CustomUserPrincipal principal) {
      return principal.getId();
    }
    return null;
  }

  private String resolveIp() {
    ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
    if (attrs == null) {
      return null;
    }
    HttpServletRequest request = attrs.getRequest();
    return request.getRemoteAddr();
  }

  private Long extractEntityId(Object[] args) {
    if (args == null) {
      return null;
    }
    Optional<Long> id = Arrays.stream(args)
        .filter(arg -> arg instanceof Long)
        .map(arg -> (Long) arg)
        .findFirst();
    if (id.isPresent()) {
      return id.get();
    }
    for (Object arg : args) {
      if (arg == null) {
        continue;
      }
      try {
        var method = arg.getClass().getMethod("getId");
        Object value = method.invoke(arg);
        if (value instanceof Long longId) {
          return longId;
        }
      } catch (Exception ignore) {
        // ignore
      }
    }
    return null;
  }
}
