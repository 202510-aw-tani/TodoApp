package com.example.todo.entity;

import java.time.LocalDateTime;
import java.time.LocalDate;

public class Todo {
  private Long id;
  private Long userId;
  private String creator;
  private String title;
  private String detail;
  private TodoStatus status;
  private TodoPriority priority;
  private Long categoryId;
  private Category category;
  private String calendarColor;
  private RepeatType repeatType;
  private Integer repeatInterval;
  private String repeatDaysOfWeek;
  private LocalDate repeatEndDate;
  private LocalDate deadline;
  private LocalDateTime createdAt;

  public boolean isCompleted() {
    return status == TodoStatus.COMPLETE;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Long getUserId() {
    return userId;
  }

  public void setUserId(Long userId) {
    this.userId = userId;
  }

  public String getCreator() {
    return creator;
  }

  public void setCreator(String creator) {
    this.creator = creator;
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

  public TodoStatus getStatus() {
    return status;
  }

  public void setStatus(TodoStatus status) {
    this.status = status;
  }

  public TodoPriority getPriority() {
    return priority;
  }

  public void setPriority(TodoPriority priority) {
    this.priority = priority;
  }

  public Long getCategoryId() {
    return categoryId;
  }

  public void setCategoryId(Long categoryId) {
    this.categoryId = categoryId;
  }

  public Category getCategory() {
    return category;
  }

  public void setCategory(Category category) {
    this.category = category;
  }

  public String getCalendarColor() {
    return calendarColor;
  }

  public void setCalendarColor(String calendarColor) {
    this.calendarColor = calendarColor;
  }

  public RepeatType getRepeatType() {
    return repeatType;
  }

  public void setRepeatType(RepeatType repeatType) {
    this.repeatType = repeatType;
  }

  public Integer getRepeatInterval() {
    return repeatInterval;
  }

  public void setRepeatInterval(Integer repeatInterval) {
    this.repeatInterval = repeatInterval;
  }

  public String getRepeatDaysOfWeek() {
    return repeatDaysOfWeek;
  }

  public void setRepeatDaysOfWeek(String repeatDaysOfWeek) {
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

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(LocalDateTime createdAt) {
    this.createdAt = createdAt;
  }
}
