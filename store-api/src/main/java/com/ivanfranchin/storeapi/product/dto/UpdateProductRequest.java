package com.ivanfranchin.storeapi.product.dto;

import com.ivanfranchin.storeapi.product.model.Product;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record UpdateProductRequest(
    @Schema(example = "MacBook Air") String name,
    @Schema(example = "2450") @Positive BigDecimal price) {

  public void update(Product product) {
    if (name != null) {
      product.setName(name);
    }
    if (price != null) {
      product.setPrice(price.toString());
    }
  }
}
