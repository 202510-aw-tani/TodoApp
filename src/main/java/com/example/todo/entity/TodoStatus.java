package com.example.todo.entity;

public enum TodoStatus {
  IN_PROGRESS,
  COMPLETE,
  HOLD;

  public String getLabel() {
    return switch (this) {
      case COMPLETE -> "完了";
      case HOLD -> "未完了";
      case IN_PROGRESS -> "進行中";
    };
  }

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
