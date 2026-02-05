package com.example.todo.urgency;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public class DueDateParser {
  private static final Pattern DATE_ONLY = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}$");
  private final ZoneId zoneId;

  public DueDateParser(Clock clock) {
    this.zoneId = clock.getZone();
  }

  public ZonedDateTime parseToZonedDateTime(String dueDate) {
    if (dueDate == null || dueDate.isBlank()) {
      return null;
    }
    String text = dueDate.trim();
    if (DATE_ONLY.matcher(text).matches()) {
      LocalDate date = LocalDate.parse(text);
      return date.atTime(LocalTime.of(23, 59, 59)).atZone(zoneId);
    }
    try {
      return OffsetDateTime.parse(text).toZonedDateTime();
    } catch (DateTimeParseException ignore) {
      // continue
    }
    try {
      return ZonedDateTime.parse(text);
    } catch (DateTimeParseException ex) {
      throw new IllegalArgumentException("Invalid dueDate format: " + dueDate, ex);
    }
  }
}
