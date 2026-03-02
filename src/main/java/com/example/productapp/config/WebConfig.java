package com.example.productapp.config;

import com.example.productapp.service.UploadService;
import java.nio.file.Path;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
  private final UploadService uploadService;

  public WebConfig(UploadService uploadService) {
    this.uploadService = uploadService;
  }

  @Override
  public void addResourceHandlers(ResourceHandlerRegistry registry) {
    Path dir = uploadService.getUploadDir();
    String location = dir.toUri().toString();
    registry.addResourceHandler("/uploads/**").addResourceLocations(location);
  }
}

