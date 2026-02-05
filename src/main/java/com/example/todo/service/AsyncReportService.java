package com.example.todo.service;

import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class AsyncReportService {
  private static final Logger logger = LoggerFactory.getLogger(AsyncReportService.class);

  @Async("taskExecutor")
  public CompletableFuture<String> generateReport(Long userId) {
    // Simulate report generation
    String report = "Report for user " + userId + " generated at " + LocalDateTime.now();
    logger.info("Generated report for user {}", userId);
    return CompletableFuture.completedFuture(report);
  }
}
