package com.example.todo.controller;

import com.example.todo.repository.UserAccountRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class UserAdminController {
  private final UserAccountRepository userAccountRepository;

  public UserAdminController(UserAccountRepository userAccountRepository) {
    this.userAccountRepository = userAccountRepository;
  }

  @GetMapping("/users")
  public String list(Model model) {
    model.addAttribute("users", userAccountRepository.findAll());
    return "admin/users";
  }
}