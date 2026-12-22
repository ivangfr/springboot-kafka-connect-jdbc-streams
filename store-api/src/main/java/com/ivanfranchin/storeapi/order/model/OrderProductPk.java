package com.ivanfranchin.storeapi.order.model;

import java.io.Serializable;
import lombok.Data;

@Data
public class OrderProductPk implements Serializable {

  private String order;
  private Long product;
}
