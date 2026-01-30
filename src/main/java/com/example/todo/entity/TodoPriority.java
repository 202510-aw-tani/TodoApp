package com.example.todo.entity;

public enum TodoPriority {
  HIGH,
  MEDIUM,
  LOW;

  public String getLabel() {
    return switch (this) {
      case HIGH -> "最優先";
      case MEDIUM -> "優先";
      case LOW -> "普通";
    };
  }

  public static TodoPriority from(String value) {
    if (value == null) {
      return null;
    }
    try {
      return TodoPriority.valueOf(value.trim().toUpperCase());
    } catch (IllegalArgumentException ex) {
      return null;
    }
  }
}
