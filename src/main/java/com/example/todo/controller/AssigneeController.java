package com.example.todo.controller;

import com.example.todo.entity.Assignee;
import com.example.todo.form.AssigneeForm;
import com.example.todo.service.AssigneeService;
import jakarta.validation.Valid;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/assignees")
public class AssigneeController {
  private final AssigneeService assigneeService;

  public AssigneeController(AssigneeService assigneeService) {
    this.assigneeService = assigneeService;
  }

  @GetMapping
  public String list(Model model) {
    model.addAttribute("assignees", assigneeService.findAll());
    if (!model.containsAttribute("assigneeForm")) {
      model.addAttribute("assigneeForm", new AssigneeForm());
    }
    return "assignees";
  }

  @PostMapping
  public String create(
      @Valid @ModelAttribute("assigneeForm") AssigneeForm form,
      BindingResult bindingResult,
      RedirectAttributes redirectAttributes) {
    if (bindingResult.hasErrors()) {
      redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.assigneeForm", bindingResult);
      redirectAttributes.addFlashAttribute("assigneeForm", form);
      return "redirect:/assignees";
    }
    if (assigneeService.findByName(form.getName()) != null) {
      redirectAttributes.addFlashAttribute("assigneeError", "担当者名は既に存在します。");
      redirectAttributes.addFlashAttribute("assigneeForm", form);
      return "redirect:/assignees";
    }
    try {
      assigneeService.create(form.getName());
    } catch (DuplicateKeyException ex) {
      redirectAttributes.addFlashAttribute("assigneeError", "担当者名は既に存在します。");
      redirectAttributes.addFlashAttribute("assigneeForm", form);
    }
    return "redirect:/assignees";
  }

  @PostMapping("/{id}/edit")
  public String edit(
      @PathVariable("id") Long id,
      @Valid @ModelAttribute("assigneeForm") AssigneeForm form,
      BindingResult bindingResult,
      RedirectAttributes redirectAttributes) {
    if (bindingResult.hasErrors()) {
      redirectAttributes.addFlashAttribute("assigneeEditError", "担当者名は既に存在します。");
      return "redirect:/assignees";
    }
    Assignee existing = assigneeService.findByName(form.getName());
    if (existing != null && !existing.getId().equals(id)) {
      redirectAttributes.addFlashAttribute("assigneeEditError", "担当者名は既に存在します。");
      return "redirect:/assignees";
    }
    try {
      assigneeService.update(id, form.getName());
    } catch (DuplicateKeyException ex) {
      redirectAttributes.addFlashAttribute("assigneeEditError", "担当者名は既に存在します。");
    }
    return "redirect:/assignees";
  }

  @PostMapping("/{id}/delete")
  public String delete(@PathVariable("id") Long id) {
    assigneeService.deleteById(id);
    return "redirect:/assignees";
  }
}
