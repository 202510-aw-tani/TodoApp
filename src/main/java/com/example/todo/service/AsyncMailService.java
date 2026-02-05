package com.example.todo.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class AsyncMailService {
  private static final Logger logger = LoggerFactory.getLogger(AsyncMailService.class);

  @Async("emailExecutor")
  public void sendTodoNotification(Long todoId, String to) {
    // Simulate email sending
    logger.info("Sending email to {} for todo {}", to, todoId);
  }
}
