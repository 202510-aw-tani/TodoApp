package com.example.todo.calendar;

import java.time.LocalDate;

public class CalendarCell {
  private final LocalDate date;
  private final String label;
  private final boolean outside;
  private final boolean today;

  public CalendarCell(LocalDate date, String label, boolean outside, boolean today) {
    this.date = date;
    this.label = label;
    this.outside = outside;
    this.today = today;
  }

  public LocalDate getDate() {
    return date;
  }

  public String getLabel() {
    return label;
  }

  public boolean isOutside() {
    return outside;
  }

  public boolean isToday() {
    return today;
  }
}
