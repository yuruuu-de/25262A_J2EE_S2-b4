package com.example.productapp.config;

import com.example.productapp.domain.Category;
import com.example.productapp.repo.CategoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataSeeder {
  @Bean
  CommandLineRunner seedCategories(CategoryRepository categoryRepository) {
    return args -> {
      ensureCategory(categoryRepository, "Điện thoại");
      ensureCategory(categoryRepository, "Laptop");
    };
  }

  private static void ensureCategory(CategoryRepository repo, String name) {
    repo.findByNameIgnoreCase(name).orElseGet(() -> repo.save(new Category(name)));
  }
}

