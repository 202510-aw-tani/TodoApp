package com.example.todo.controller;

import com.example.todo.entity.Todo;
import com.example.todo.service.TodoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping
public class TodoController {
  private final TodoService todoService;

  public TodoController(TodoService todoService) {
    this.todoService = todoService;
  }

  @GetMapping("/")
  public String root() {
    return "redirect:/todos";
  }

  @GetMapping("/todos")
  public String list(
      @RequestParam(name = "keyword", required = false) String keyword,
      @RequestParam(name = "sort", required = false, defaultValue = "createdAt") String sort,
      @RequestParam(name = "direction", required = false, defaultValue = "desc") String direction,
      Model model) {
    List<Todo> todos = todoService.findTodos(keyword, sort, direction);
    model.addAttribute("todos", todos);
    model.addAttribute("keyword", keyword);
    model.addAttribute("sort", sort);
    model.addAttribute("direction", direction);
    return "index";
  }

  @GetMapping("/todos/new")
  public String createForm(Model model) {
    model.addAttribute("todo", new Todo());
    model.addAttribute("isEdit", false);
    return "create";
  }

  @PostMapping("/todos/confirm")
  public String confirm(@Valid @ModelAttribute("todo") Todo todo, BindingResult bindingResult, Model model) {
    if (bindingResult.hasErrors()) {
      model.addAttribute("isEdit", todo.getId() != null);
      return "create";
    }
    model.addAttribute("isEdit", todo.getId() != null);
    return "confirm";
  }

  @PostMapping("/todos/back")
  public String back(@ModelAttribute("todo") Todo todo, Model model) {
    model.addAttribute("isEdit", todo.getId() != null);
    return "create";
  }

  @PostMapping("/todos/complete")
  public String complete(
      @Valid @ModelAttribute("todo") Todo todo,
      BindingResult bindingResult,
      RedirectAttributes redirectAttributes,
      Model model) {
    if (bindingResult.hasErrors()) {
      model.addAttribute("isEdit", todo.getId() != null);
      return "create";
    }
    Todo saved = todoService.save(todo);
    redirectAttributes.addAttribute("id", saved.getId());
    return "redirect:/todos/complete";
  }

  @GetMapping("/todos/complete")
  public String completeView(@RequestParam("id") Long id, Model model) {
    return todoService.findById(id)
        .map(todo -> {
          model.addAttribute("todo", todo);
          return "complete";
        })
        .orElse("redirect:/todos");
  }

  @GetMapping("/todos/{id}/edit")
  public String edit(@PathVariable("id") Long id, Model model) {
    Todo todo = todoService.findById(id).orElse(null);
    if (todo == null) {
      return "redirect:/todos";
    }
    model.addAttribute("todo", todo);
    model.addAttribute("isEdit", true);
    return "create";
  }

  @PostMapping("/todos/{id}/delete")
  public String delete(@PathVariable("id") Long id) {
    todoService.deleteById(id);
    return "redirect:/todos";
  }
}
