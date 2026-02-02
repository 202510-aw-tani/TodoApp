package com.example.todo.security;

import com.example.todo.entity.UserAccount;
import com.example.todo.repository.UserAccountRepository;
import java.util.List;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {
  private final UserAccountRepository userAccountRepository;

  public CustomUserDetailsService(UserAccountRepository userAccountRepository) {
    this.userAccountRepository = userAccountRepository;
  }

  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    UserAccount user = userAccountRepository.findByUsername(username)
        .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    String role = normalizeRole(user.getRole());
    return new User(user.getUsername(), user.getPassword(),
        List.of(new SimpleGrantedAuthority(role)));
  }

  private String normalizeRole(String role) {
    if (role == null || role.isBlank()) {
      return "ROLE_USER";
    }
    return role.startsWith("ROLE_") ? role : "ROLE_" + role;
  }
}
