package com.example.todo.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AssigneeForm {
  private Long id;

  @NotBlank(message = "{assignee.name.required}")
  @Size(max = 50, message = "{assignee.name.size}")
  private String name;

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }
}
