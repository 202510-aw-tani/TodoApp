package com.example.todo.repository;

import com.example.todo.entity.UserAccount;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class UserAccountRepository {
  private final JdbcTemplate jdbcTemplate;

  public UserAccountRepository(JdbcTemplate jdbcTemplate) {
    this.jdbcTemplate = jdbcTemplate;
  }

  public Optional<UserAccount> findByUsername(String username) {
    String sql = "SELECT id, username, password, role FROM users WHERE username = ?";
    return jdbcTemplate.query(sql, userRowMapper(), username).stream().findFirst();
  }

  public List<UserAccount> findAll() {
    String sql = "SELECT id, username, password, role FROM users ORDER BY id";
    return jdbcTemplate.query(sql, userRowMapper());
  }

  public int count() {
    Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM users", Integer.class);
    return count == null ? 0 : count;
  }

  public void insert(UserAccount user) {
    String sql = "INSERT INTO users (username, password, role) VALUES (?, ?, ?)";
    jdbcTemplate.update(sql, user.getUsername(), user.getPassword(), user.getRole());
  }

  private RowMapper<UserAccount> userRowMapper() {
    return new RowMapper<>() {
      @Override
      public UserAccount mapRow(ResultSet rs, int rowNum) throws SQLException {
        UserAccount user = new UserAccount();
        user.setId(rs.getLong("id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setRole(rs.getString("role"));
        return user;
      }
    };
  }
}