package com.example.productapp.web;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

public class ProductForm {
  @NotBlank(message = "Mã sản phẩm không được để trống")
  @Size(max = 50, message = "Mã sản phẩm tối đa 50 ký tự")
  private String code;

  @NotBlank(message = "Tên sản phẩm không được để trống")
  @Size(max = 200, message = "Tên sản phẩm không quá 200 ký tự")
  private String name;

  @NotNull(message = "Giá sản phẩm không được để trống")
  @Min(value = 1, message = "Giá sản phẩm phải lớn hơn 0")
  @Max(value = 9999999, message = "Giá sản phẩm tối đa 9999999")
  private Integer price;

  @NotNull(message = "Danh mục không được để trống")
  private Long categoryId;

  private MultipartFile image;

  public String getCode() {
    return code;
  }

  public void setCode(String code) {
    this.code = code;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public Integer getPrice() {
    return price;
  }

  public void setPrice(Integer price) {
    this.price = price;
  }

  public Long getCategoryId() {
    return categoryId;
  }

  public void setCategoryId(Long categoryId) {
    this.categoryId = categoryId;
  }

  public MultipartFile getImage() {
    return image;
  }

  public void setImage(MultipartFile image) {
    this.image = image;
  }
}

