package com.example.todo.security;

import com.example.todo.entity.UserAccount;
import com.example.todo.repository.UserAccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class UserDataInitializer implements CommandLineRunner {
  private final UserAccountRepository userAccountRepository;
  private final PasswordEncoder passwordEncoder;

  public UserDataInitializer(
      UserAccountRepository userAccountRepository,
      PasswordEncoder passwordEncoder) {
    this.userAccountRepository = userAccountRepository;
    this.passwordEncoder = passwordEncoder;
  }

  @Override
  public void run(String... args) {
    if (userAccountRepository.count() > 0) {
      return;
    }
    UserAccount user = new UserAccount();
    user.setUsername("user");
    user.setPassword(passwordEncoder.encode("password"));
    user.setRole("ROLE_USER");
    userAccountRepository.insert(user);
  }
}
