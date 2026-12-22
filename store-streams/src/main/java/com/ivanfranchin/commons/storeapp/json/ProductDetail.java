package com.ivanfranchin.commons.storeapp.json;

import java.math.BigDecimal;
import lombok.Data;

// If this class is converted to record, serialization exception will be thrown
@Data
public class ProductDetail {

  private Long id;
  private String name;
  private BigDecimal price;
  private Integer unit;
}
