package com.example.todo.controller;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.example.todo.entity.Category;
import com.example.todo.entity.Todo;
import com.example.todo.security.CustomUserPrincipal;
import com.example.todo.service.CategoryService;
import com.example.todo.service.TodoAttachmentService;
import com.example.todo.service.TodoService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TodoControllerIntegrationTest {
  @Autowired
  private MockMvc mockMvc;

  @MockBean
  private TodoService todoService;

  @MockBean
  private CategoryService categoryService;

  @MockBean
  private TodoAttachmentService todoAttachmentService;

  @Test
  void list_rendersIndex() throws Exception {
    Category category = new Category();
    category.setId(1L);
    category.setName("仕事");
    when(categoryService.findAll()).thenReturn(List.of(category));

    Todo todo = new Todo();
    todo.setId(1L);
    todo.setTitle("Test");
    when(todoService.findTodosPaged(
        org.mockito.ArgumentMatchers.any(),
        org.mockito.ArgumentMatchers.any(),
        org.mockito.ArgumentMatchers.any(),
        org.mockito.ArgumentMatchers.any(),
        org.mockito.ArgumentMatchers.any(),
        org.mockito.ArgumentMatchers.any(),
        org.mockito.ArgumentMatchers.anyInt(),
        org.mockito.ArgumentMatchers.anyInt()))
        .thenReturn(new PageImpl<>(List.of(todo)));

    CustomUserPrincipal principal = new CustomUserPrincipal(
        1L,
        "user",
        "password",
        List.of(new SimpleGrantedAuthority("ROLE_USER")));

    mockMvc.perform(get("/todos").with(user(principal)))
        .andExpect(status().isOk())
        .andExpect(view().name("index"))
        .andExpect(model().attributeExists("todos"))
        .andExpect(model().attributeExists("categories"));
  }
}
