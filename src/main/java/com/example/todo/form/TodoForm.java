package com.example.todo.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public class TodoForm {
  private Long id;

  @NotBlank(message = "{todo.author.required}")
  @Size(max = 50, message = "{todo.author.size}")
  private String author;

  @NotBlank(message = "{todo.title.required}")
  @Size(max = 100, message = "{todo.title.size}")
  private String title;

  @Size(max = 500, message = "{todo.detail.size}")
  private String detail;
  private String priority;
  private Long categoryId;
  private String calendarColor;
  private String repeatType;
  private Integer repeatInterval;
  private java.util.List<String> repeatDaysOfWeek;
  private LocalDate repeatEndDate;
  private LocalDate deadline;

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getAuthor() {
    return author;
  }

  public void setAuthor(String author) {
    this.author = author;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public String getDetail() {
    return detail;
  }

  public void setDetail(String detail) {
    this.detail = detail;
  }

  public String getPriority() {
    return priority;
  }

  public void setPriority(String priority) {
    this.priority = priority;
  }

  public Long getCategoryId() {
    return categoryId;
  }

  public void setCategoryId(Long categoryId) {
    this.categoryId = categoryId;
  }

  public String getCalendarColor() {
    return calendarColor;
  }

  public void setCalendarColor(String calendarColor) {
    this.calendarColor = calendarColor;
  }

  public String getRepeatType() {
    return repeatType;
  }

  public void setRepeatType(String repeatType) {
    this.repeatType = repeatType;
  }

  public Integer getRepeatInterval() {
    return repeatInterval;
  }

  public void setRepeatInterval(Integer repeatInterval) {
    this.repeatInterval = repeatInterval;
  }

  public java.util.List<String> getRepeatDaysOfWeek() {
    return repeatDaysOfWeek;
  }

  public void setRepeatDaysOfWeek(java.util.List<String> repeatDaysOfWeek) {
    this.repeatDaysOfWeek = repeatDaysOfWeek;
  }

  public LocalDate getRepeatEndDate() {
    return repeatEndDate;
  }

  public void setRepeatEndDate(LocalDate repeatEndDate) {
    this.repeatEndDate = repeatEndDate;
  }

  public LocalDate getDeadline() {
    return deadline;
  }

  public void setDeadline(LocalDate deadline) {
    this.deadline = deadline;
  }
}
