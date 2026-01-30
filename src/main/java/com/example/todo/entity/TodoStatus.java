package com.example.todo.entity;

public enum TodoStatus {
  IN_PROGRESS,
  COMPLETE,
  HOLD;

  public static TodoStatus from(String value) {
    if (value == null) {
      return IN_PROGRESS;
    }
    try {
      return TodoStatus.valueOf(value.trim().toUpperCase());
    } catch (IllegalArgumentException ex) {
      return IN_PROGRESS;
    }
  }
}
