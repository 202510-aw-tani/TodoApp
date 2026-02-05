package com.example.todo.urgency;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZonedDateTime;
import org.springframework.stereotype.Component;

@Component
public class UrgencyEvaluator {
  private final DueDateParser dueDateParser;
  private final Clock clock;

  public UrgencyEvaluator(DueDateParser dueDateParser, Clock clock) {
    this.dueDateParser = dueDateParser;
    this.clock = clock;
  }

  public UrgencyResult evaluate(String dueDate, Instant now) {
    ZonedDateTime dueZoned = dueDateParser.parseToZonedDateTime(dueDate);
    if (dueZoned == null) {
      return new UrgencyResult(Urgency.NONE, "neutral", null, null);
    }
    Instant dueInstant = dueZoned.toInstant();
    long remainingSeconds = Duration.between(now, dueInstant).getSeconds();
    if (dueInstant.isBefore(now)) {
      return new UrgencyResult(Urgency.OVERDUE, "redStrong", "期限切れ", remainingSeconds);
    }
    long sixHours = Duration.ofHours(6).getSeconds();
    long twentyFourHours = Duration.ofHours(24).getSeconds();
    long threeDays = Duration.ofDays(3).getSeconds();
    long sevenDays = Duration.ofDays(7).getSeconds();

    if (remainingSeconds <= sixHours) {
      return new UrgencyResult(Urgency.SOON_6H, "orangeStrong", "まもなく", remainingSeconds);
    }
    if (remainingSeconds <= twentyFourHours) {
      return new UrgencyResult(Urgency.SOON_24H, "orange", "今日/明日", remainingSeconds);
    }
    if (remainingSeconds <= threeDays) {
      return new UrgencyResult(Urgency.SOON_3D, "yellow", "数日以内", remainingSeconds);
    }
    if (remainingSeconds <= sevenDays) {
      return new UrgencyResult(Urgency.SOON_7D, "coolLight", "今週", remainingSeconds);
    }
    return new UrgencyResult(Urgency.LATER, "neutral", null, remainingSeconds);
  }

  public UrgencyResult evaluate(String dueDate) {
    return evaluate(dueDate, clock.instant());
  }
}
