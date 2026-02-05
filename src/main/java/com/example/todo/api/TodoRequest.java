package com.example.todo.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public class TodoRequest {
  @NotBlank(message = "{todo.creator.required}")
  @Size(max = 100, message = "{todo.creator.size}")
  private String creator;

  @NotBlank(message = "{todo.title.required}")
  @Size(max = 200, message = "{todo.title.api.size}")
  private String title;

  @Size(max = 1000, message = "{todo.detail.api.size}")
  private String detail;

  private String status;
  private String priority;
  private Long categoryId;
  private LocalDate deadline;
  private String repeatType;
  private Integer repeatInterval;
  private String repeatDaysOfWeek;
  private LocalDate repeatEndDate;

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

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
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

  public LocalDate getDeadline() {
    return deadline;
  }

  public void setDeadline(LocalDate deadline) {
    this.deadline = deadline;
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
}
