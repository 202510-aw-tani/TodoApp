package com.example.todo.repeat;

import com.example.todo.entity.RepeatType;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RepeatCalculatorTest {

  @Test
  void dailyIntervalOne() {
    LocalDate due = LocalDate.of(2026, 2, 10);
    LocalDate next = RepeatCalculator.nextDate(due, RepeatType.DAILY, 1, Set.of(), null);
    assertEquals(LocalDate.of(2026, 2, 11), next);
  }

  @Test
  void weeklyWithDaysChoosesNextDay() {
    LocalDate due = LocalDate.of(2026, 2, 10); // Tue
    Set<DayOfWeek> days = Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY);
    LocalDate next = RepeatCalculator.nextDate(due, RepeatType.WEEKLY, 1, days, null);
    assertEquals(LocalDate.of(2026, 2, 16), next); // next week Monday
  }

  @Test
  void weeklyWithoutDaysUsesSameWeekday() {
    LocalDate due = LocalDate.of(2026, 2, 10); // Tue
    LocalDate next = RepeatCalculator.nextDate(due, RepeatType.WEEKLY, 2, Set.of(), null);
    assertEquals(LocalDate.of(2026, 2, 24), next);
  }

  @Test
  void monthlyFallsBackToEndOfMonth() {
    LocalDate due = LocalDate.of(2026, 1, 31);
    LocalDate next = RepeatCalculator.nextDate(due, RepeatType.MONTHLY, 1, Set.of(), null);
    assertEquals(LocalDate.of(2026, 2, 28), next);
  }

  @Test
  void endDateStopsGeneration() {
    LocalDate due = LocalDate.of(2026, 2, 10);
    LocalDate end = LocalDate.of(2026, 2, 10);
    LocalDate next = RepeatCalculator.nextDate(due, RepeatType.DAILY, 1, Set.of(), end);
    assertNull(next);
  }
}
