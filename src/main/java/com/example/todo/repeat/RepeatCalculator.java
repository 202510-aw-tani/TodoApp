package com.example.todo.repeat;

import com.example.todo.entity.RepeatType;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class RepeatCalculator {
  private static final List<DayOfWeek> WEEK_ORDER = List.of(
      DayOfWeek.SUNDAY,
      DayOfWeek.MONDAY,
      DayOfWeek.TUESDAY,
      DayOfWeek.WEDNESDAY,
      DayOfWeek.THURSDAY,
      DayOfWeek.FRIDAY,
      DayOfWeek.SATURDAY
  );

  private RepeatCalculator() {
  }

  public static LocalDate nextDate(
      LocalDate dueDate,
      RepeatType repeatType,
      Integer interval,
      Set<DayOfWeek> daysOfWeek,
      LocalDate repeatEndDate) {
    if (dueDate == null || repeatType == null || repeatType == RepeatType.NONE) {
      return null;
    }
    int safeInterval = interval == null || interval < 1 ? 1 : interval;
    LocalDate next;
    switch (repeatType) {
      case DAILY -> next = dueDate.plusDays(safeInterval);
      case WEEKLY -> next = nextWeekly(dueDate, safeInterval, daysOfWeek);
      case MONTHLY -> next = nextMonthly(dueDate, safeInterval);
      default -> next = null;
    }
    if (next == null) {
      return null;
    }
    if (repeatEndDate != null && next.isAfter(repeatEndDate)) {
      return null;
    }
    return next;
  }

  public static Set<DayOfWeek> parseDays(String csv) {
    Set<DayOfWeek> result = new LinkedHashSet<>();
    if (csv == null || csv.isBlank()) {
      return result;
    }
    for (String token : csv.split(",")) {
      String trimmed = token.trim();
      if (trimmed.isEmpty()) {
        continue;
      }
      result.add(DayOfWeek.valueOf(trimmed));
    }
    return result;
  }

  public static String formatDays(Set<DayOfWeek> days) {
    if (days == null || days.isEmpty()) {
      return "";
    }
    StringBuilder builder = new StringBuilder();
    for (DayOfWeek day : WEEK_ORDER) {
      if (!days.contains(day)) {
        continue;
      }
      if (builder.length() > 0) {
        builder.append(',');
      }
      builder.append(day.name());
    }
    return builder.toString();
  }

  private static LocalDate nextWeekly(LocalDate dueDate, int interval, Set<DayOfWeek> daysOfWeek) {
    if (daysOfWeek == null || daysOfWeek.isEmpty()) {
      return dueDate.plusWeeks(interval);
    }
    LocalDate start = dueDate.plusWeeks(interval);
    for (int i = 0; i < 7; i++) {
      LocalDate candidate = start.plusDays(i);
      if (daysOfWeek.contains(candidate.getDayOfWeek())) {
        return candidate;
      }
    }
    return dueDate.plusWeeks(interval);
  }

  private static LocalDate nextMonthly(LocalDate dueDate, int interval) {
    YearMonth nextMonth = YearMonth.from(dueDate).plusMonths(interval);
    int day = Math.min(dueDate.getDayOfMonth(), nextMonth.lengthOfMonth());
    return nextMonth.atDay(day);
  }
}
