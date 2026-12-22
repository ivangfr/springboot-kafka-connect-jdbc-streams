package com.ivanfranchin.storeapi.product.dto;

import com.ivanfranchin.storeapi.product.model.Product;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record AddProductRequest(
    @Schema(example = "MacBook Pro") @NotBlank String name,
    @Schema(example = "2500") @NotNull @Positive BigDecimal price) {

  public Product toDomain() {
    Product product = new Product();
    product.setName(name);
    product.setPrice(price.toString());
    return product;
  }
}
