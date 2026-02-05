package com.example.todo.service;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.springframework.stereotype.Service;

@Service
public class AsyncTaskFacade {
  private final AsyncReportService asyncReportService;

  public AsyncTaskFacade(AsyncReportService asyncReportService) {
    this.asyncReportService = asyncReportService;
  }

  public String generateReportWithTimeout(Long userId, long timeoutMs) throws TimeoutException {
    CompletableFuture<String> future = asyncReportService.generateReport(userId);
    try {
      return future.get(timeoutMs, TimeUnit.MILLISECONDS);
    } catch (TimeoutException ex) {
      throw ex;
    } catch (InterruptedException ex) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("Async report interrupted", ex);
    } catch (ExecutionException ex) {
      throw new IllegalStateException("Async report failed", ex);
    }
  }
}
