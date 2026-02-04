package com.example.todo.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileStorageService {
  private final Path storageDir;

  public FileStorageService(@Value("${app.filestorage.path:uploads}") String storagePath) {
    this.storageDir = Paths.get(storagePath).toAbsolutePath().normalize();
    try {
      Files.createDirectories(this.storageDir);
    } catch (IOException ex) {
      throw new IllegalStateException("Failed to create storage directory: " + this.storageDir, ex);
    }
  }

  public String sanitizeFilename(String filename) {
    if (!StringUtils.hasText(filename)) {
      return "unknown";
    }
    String normalized = filename.replace("\\", "/");
    String baseName = Paths.get(normalized).getFileName().toString();
    if (baseName.contains("..")) {
      baseName = baseName.replace("..", "");
    }
    return baseName.trim();
  }

  public String store(MultipartFile file) {
    String original = sanitizeFilename(file.getOriginalFilename());
    String extension = "";
    int dotIndex = original.lastIndexOf('.');
    if (dotIndex > -1 && dotIndex < original.length() - 1) {
      extension = original.substring(dotIndex);
    }
    String storedName = UUID.randomUUID() + extension;
    Path target = storageDir.resolve(storedName).normalize();
    try (InputStream in = file.getInputStream()) {
      Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
    } catch (IOException ex) {
      throw new IllegalStateException("Failed to store file: " + original, ex);
    }
    return storedName;
  }

  public Resource loadAsResource(String storedFilename) {
    try {
      Path file = storageDir.resolve(storedFilename).normalize();
      Resource resource = new UrlResource(file.toUri());
      if (resource.exists() && resource.isReadable()) {
        return resource;
      }
      throw new IllegalStateException("File not found: " + storedFilename);
    } catch (IOException ex) {
      throw new IllegalStateException("Failed to read file: " + storedFilename, ex);
    }
  }

  public void delete(String storedFilename) {
    try {
      Path file = storageDir.resolve(storedFilename).normalize();
      Files.deleteIfExists(file);
    } catch (IOException ex) {
      throw new IllegalStateException("Failed to delete file: " + storedFilename, ex);
    }
  }
}
