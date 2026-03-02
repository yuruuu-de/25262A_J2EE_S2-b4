package com.example.productapp.web;

import com.example.productapp.domain.Category;
import com.example.productapp.domain.Product;
import com.example.productapp.repo.CategoryRepository;
import com.example.productapp.repo.ProductRepository;
import com.example.productapp.service.UploadService;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import javax.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/products")
public class ProductController {
  private final ProductRepository productRepository;
  private final CategoryRepository categoryRepository;
  private final UploadService uploadService;

  public ProductController(
      ProductRepository productRepository,
      CategoryRepository categoryRepository,
      UploadService uploadService) {
    this.productRepository = productRepository;
    this.categoryRepository = categoryRepository;
    this.uploadService = uploadService;
  }

  @ModelAttribute("categories")
  public List<Category> categories() {
    return categoryRepository.findAll();
  }

  @GetMapping
  public String list(@RequestParam(name = "q", required = false) String q, Model model) {
    List<Product> products =
        (q == null || q.trim().isEmpty())
            ? productRepository.findAllWithCategory()
            : productRepository.searchByName(q.trim());
    model.addAttribute("products", products);
    model.addAttribute("q", q == null ? "" : q);
    return "products/list";
  }

  @GetMapping("/create")
  public String createForm(Model model) {
    if (!model.containsAttribute("productForm")) {
      model.addAttribute("productForm", new ProductForm());
    }
    model.addAttribute("mode", "create");
    return "products/form";
  }

  @PostMapping("/create")
  public String create(
      @Valid @ModelAttribute("productForm") ProductForm form,
      BindingResult bindingResult,
      Model model,
      RedirectAttributes redirectAttributes) {
    validateImageRequired(form, bindingResult);
    Category category = resolveCategory(form.getCategoryId(), bindingResult);

    if (bindingResult.hasErrors()) {
      model.addAttribute("mode", "create");
      return "products/form";
    }

    String filename;
    try {
      filename = uploadService.store(form.getImage());
    } catch (IOException e) {
      bindingResult.addError(new FieldError("productForm", "image", "Upload hình ảnh thất bại"));
      model.addAttribute("mode", "create");
      return "products/form";
    }

    Product product = new Product(form.getCode().trim(), form.getName().trim(), form.getPrice(), filename, category);
    try {
      productRepository.save(product);
    } catch (DataIntegrityViolationException e) {
      bindingResult.addError(new FieldError("productForm", "code", "Mã sản phẩm đã tồn tại"));
      model.addAttribute("mode", "create");
      return "products/form";
    }

    redirectAttributes.addFlashAttribute("success", "Thêm sản phẩm thành công");
    return "redirect:/products";
  }

  @GetMapping("/{id}/edit")
  public String editForm(@PathVariable("id") Long id, Model model) {
    Product product =
        productRepository
            .findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Product not found"));

    if (!model.containsAttribute("productForm")) {
      ProductForm form = new ProductForm();
      form.setCode(product.getCode());
      form.setName(product.getName());
      form.setPrice(product.getPrice());
      form.setCategoryId(product.getCategory().getId());
      model.addAttribute("productForm", form);
    }

    model.addAttribute("mode", "edit");
    model.addAttribute("productId", product.getId());
    model.addAttribute("existingImage", product.getImageFilename());
    return "products/form";
  }

  @PostMapping("/{id}/edit")
  public String edit(
      @PathVariable("id") Long id,
      @Valid @ModelAttribute("productForm") ProductForm form,
      BindingResult bindingResult,
      Model model,
      RedirectAttributes redirectAttributes) {
    Product product =
        productRepository
            .findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Product not found"));

    Category category = resolveCategory(form.getCategoryId(), bindingResult);
    if (bindingResult.hasErrors()) {
      model.addAttribute("mode", "edit");
      model.addAttribute("productId", id);
      model.addAttribute("existingImage", product.getImageFilename());
      return "products/form";
    }

    product.setCode(form.getCode().trim());
    product.setName(form.getName().trim());
    product.setPrice(form.getPrice());
    product.setCategory(category);

    if (form.getImage() != null && !form.getImage().isEmpty()) {
      try {
        String filename = uploadService.store(form.getImage());
        product.setImageFilename(filename);
      } catch (IOException e) {
        bindingResult.addError(new FieldError("productForm", "image", "Upload hình ảnh thất bại"));
        model.addAttribute("mode", "edit");
        model.addAttribute("productId", id);
        model.addAttribute("existingImage", product.getImageFilename());
        return "products/form";
      }
    }

    try {
      productRepository.save(product);
    } catch (DataIntegrityViolationException e) {
      bindingResult.addError(new FieldError("productForm", "code", "Mã sản phẩm đã tồn tại"));
      model.addAttribute("mode", "edit");
      model.addAttribute("productId", id);
      model.addAttribute("existingImage", product.getImageFilename());
      return "products/form";
    }

    redirectAttributes.addFlashAttribute("success", "Cập nhật sản phẩm thành công");
    return "redirect:/products";
  }

  @PostMapping("/{id}/delete")
  public String delete(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
    productRepository.deleteById(id);
    redirectAttributes.addFlashAttribute("success", "Đã xóa sản phẩm");
    return "redirect:/products";
  }

  private void validateImageRequired(ProductForm form, BindingResult bindingResult) {
    if (form.getImage() == null || form.getImage().isEmpty()) {
      bindingResult.addError(new FieldError("productForm", "image", "Không có tệp nào được chọn"));
    }
  }

  private Category resolveCategory(Long categoryId, BindingResult bindingResult) {
    if (categoryId == null) {
      return null;
    }
    Optional<Category> category = categoryRepository.findById(categoryId);
    if (category.isEmpty()) {
      bindingResult.addError(new FieldError("productForm", "categoryId", "Danh mục không hợp lệ"));
      return null;
    }
    return category.get();
  }
}

