package com.example.todo.service;

import com.example.todo.entity.TodoAttachment;
import com.example.todo.repository.TodoAttachmentMapper;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class TodoAttachmentService {
  private final TodoAttachmentMapper todoAttachmentMapper;
  private final FileStorageService fileStorageService;

  public TodoAttachmentService(
      TodoAttachmentMapper todoAttachmentMapper,
      FileStorageService fileStorageService) {
    this.todoAttachmentMapper = todoAttachmentMapper;
    this.fileStorageService = fileStorageService;
  }

  @Transactional(rollbackFor = Exception.class)
  public TodoAttachment addAttachment(Long todoId, MultipartFile file) {
    String originalFilename = fileStorageService.sanitizeFilename(file.getOriginalFilename());
    String storedFilename = fileStorageService.store(file);
    TodoAttachment attachment = new TodoAttachment();
    attachment.setTodoId(todoId);
    attachment.setOriginalFilename(originalFilename);
    attachment.setStoredFilename(storedFilename);
    attachment.setContentType(file.getContentType());
    attachment.setSize(file.getSize());
    int inserted = todoAttachmentMapper.insert(attachment);
    if (inserted != 1) {
      throw new IllegalStateException("Failed to insert attachment metadata.");
    }
    return attachment;
  }

  @Transactional(readOnly = true)
  public List<TodoAttachment> findByTodoId(Long todoId) {
    return todoAttachmentMapper.findByTodoId(todoId);
  }

  @Transactional(readOnly = true)
  public TodoAttachment findById(Long id) {
    return todoAttachmentMapper.findById(id);
  }

  @Transactional(rollbackFor = Exception.class)
  public void deleteAttachment(Long id) {
    TodoAttachment attachment = todoAttachmentMapper.findById(id);
    if (attachment == null) {
      return;
    }
    int deleted = todoAttachmentMapper.deleteById(id);
    if (deleted != 1) {
      throw new IllegalStateException("Failed to delete attachment metadata.");
    }
    fileStorageService.delete(attachment.getStoredFilename());
  }
}
