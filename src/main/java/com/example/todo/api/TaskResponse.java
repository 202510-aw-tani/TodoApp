package com.example.todo.api;

public class TaskResponse {
  private String id;
  private String title;
  private String dueDate;
  private boolean completed;
  private String urgency;
  private String token;
  private String label;
  private Long remainingSeconds;
  private String tokenSuffix;

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public String getDueDate() {
    return dueDate;
  }

  public void setDueDate(String dueDate) {
    this.dueDate = dueDate;
  }

  public boolean isCompleted() {
    return completed;
  }

  public void setCompleted(boolean completed) {
    this.completed = completed;
  }

  public String getUrgency() {
    return urgency;
  }

  public void setUrgency(String urgency) {
    this.urgency = urgency;
  }

  public String getToken() {
    return token;
  }

  public void setToken(String token) {
    this.token = token;
  }

  public String getLabel() {
    return label;
  }

  public void setLabel(String label) {
    this.label = label;
  }

  public Long getRemainingSeconds() {
    return remainingSeconds;
  }

  public void setRemainingSeconds(Long remainingSeconds) {
    this.remainingSeconds = remainingSeconds;
  }

  public String getTokenSuffix() {
    return tokenSuffix;
  }

  public void setTokenSuffix(String tokenSuffix) {
    this.tokenSuffix = tokenSuffix;
  }
}
