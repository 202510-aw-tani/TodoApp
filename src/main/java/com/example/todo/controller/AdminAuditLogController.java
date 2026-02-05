package com.example.todo.controller;

import com.example.todo.entity.AuditLog;
import com.example.todo.service.AuditLogService;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin/audit-logs")
public class AdminAuditLogController {
  private final AuditLogService auditLogService;

  public AdminAuditLogController(AuditLogService auditLogService) {
    this.auditLogService = auditLogService;
  }

  @GetMapping
  public String list(
      @RequestParam(name = "action", required = false) String action,
      @RequestParam(name = "entityType", required = false) String entityType,
      @RequestParam(name = "userId", required = false) Long userId,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "size", required = false, defaultValue = "20") int size,
      Model model) {
    List<AuditLog> logs = auditLogService.search(action, entityType, userId, page, size);
    model.addAttribute("logs", logs);
    model.addAttribute("action", action);
    model.addAttribute("entityType", entityType);
    model.addAttribute("userId", userId);
    model.addAttribute("page", page);
    model.addAttribute("size", size);
    return "admin/audit_logs";
  }
}
