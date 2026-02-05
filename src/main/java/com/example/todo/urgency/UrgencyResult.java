package com.example.todo.urgency;

public class UrgencyResult {
  private final Urgency urgency;
  private final String token;
  private final String label;
  private final Long remainingSeconds;

  public UrgencyResult(Urgency urgency, String token, String label, Long remainingSeconds) {
    this.urgency = urgency;
    this.token = token;
    this.label = label;
    this.remainingSeconds = remainingSeconds;
  }

  public Urgency getUrgency() {
    return urgency;
  }

  public String getToken() {
    return token;
  }

  public String getLabel() {
    return label;
  }

  public Long getRemainingSeconds() {
    return remainingSeconds;
  }
}
