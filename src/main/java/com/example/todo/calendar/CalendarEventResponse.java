package com.example.todo.calendar;

public class CalendarEventResponse {
  private String id;
  private String title;
  private String date;
  private String assigneeUserId;
  private String colorKey;
  private String urgency;
  private String label;

  public CalendarEventResponse() {
  }

  public CalendarEventResponse(
      String id,
      String title,
      String date,
      String assigneeUserId,
      String colorKey,
      String urgency,
      String label) {
    this.id = id;
    this.title = title;
    this.date = date;
    this.assigneeUserId = assigneeUserId;
    this.colorKey = colorKey;
    this.urgency = urgency;
    this.label = label;
  }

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

  public String getDate() {
    return date;
  }

  public void setDate(String date) {
    this.date = date;
  }

  public String getAssigneeUserId() {
    return assigneeUserId;
  }

  public void setAssigneeUserId(String assigneeUserId) {
    this.assigneeUserId = assigneeUserId;
  }

  public String getColorKey() {
    return colorKey;
  }

  public void setColorKey(String colorKey) {
    this.colorKey = colorKey;
  }

  public String getUrgency() {
    return urgency;
  }

  public void setUrgency(String urgency) {
    this.urgency = urgency;
  }

  public String getLabel() {
    return label;
  }

  public void setLabel(String label) {
    this.label = label;
  }
}
