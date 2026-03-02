package com.example.productapp.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
public class UploadService {
  private static final Set<String> ALLOWED_EXT = Set.of("jpg", "jpeg", "png", "gif", "webp");

  private final Path uploadDir;

  public UploadService(@Value("${app.upload-dir:uploads}") String uploadDir) {
    this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
  }

  public Path getUploadDir() {
    return uploadDir;
  }

  public String store(MultipartFile file) throws IOException {
    if (file == null || file.isEmpty()) {
      return null;
    }

    Files.createDirectories(uploadDir);

    String original = StringUtils.cleanPath(file.getOriginalFilename() == null ? "" : file.getOriginalFilename());
    String ext = getLowerExtension(original);
    if (ext == null || !ALLOWED_EXT.contains(ext)) {
      throw new IOException("File type not allowed");
    }

    String safeName = UUID.randomUUID() + "." + ext;
    Path target = uploadDir.resolve(safeName).normalize();
    if (!target.startsWith(uploadDir)) {
      throw new IOException("Invalid path");
    }

    try (InputStream in = file.getInputStream()) {
      Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
    }
    return safeName;
  }

  private static String getLowerExtension(String filename) {
    int idx = filename.lastIndexOf('.');
    if (idx < 0 || idx == filename.length() - 1) {
      return null;
    }
    return filename.substring(idx + 1).toLowerCase();
  }
}

