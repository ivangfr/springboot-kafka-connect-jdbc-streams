package com.ivanfranchin.storeapi.order.dto;

import com.ivanfranchin.storeapi.customer.model.Customer;
import com.ivanfranchin.storeapi.order.model.Order;
import com.ivanfranchin.storeapi.order.model.OrderProduct;
import com.ivanfranchin.storeapi.order.model.OrderStatus;
import com.ivanfranchin.storeapi.order.model.PaymentType;
import com.ivanfranchin.storeapi.product.model.Product;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record CreateOrderRequest(
    @Schema(example = "1") @NotNull Long customerId,
    @Schema(example = "BITCOIN") @NotNull PaymentType paymentType,
    @Schema(example = "OPEN") @NotNull OrderStatus status,
    @Valid @NotNull @NotEmpty List<CreateOrderProductRequest> products) {

  public Order toDomain(Customer customer, Map<Long, Product> productsById) {
    Map<Long, Integer> productUnits = new LinkedHashMap<>();
    for (CreateOrderProductRequest product : products) {
      productUnits.merge(product.id(), product.unit(), Integer::sum);
    }
    Order order = new Order();
    order.setId(UUID.randomUUID().toString());
    order.setPaymentType(paymentType);
    order.setStatus(status);
    order.setCustomer(customer);
    productUnits.forEach(
        (productId, unit) -> {
          OrderProduct orderProduct = new OrderProduct();
          orderProduct.setOrder(order);
          orderProduct.setProduct(productsById.get(productId));
          orderProduct.setUnit(unit);
          order.getOrderProducts().add(orderProduct);
        });
    return order;
  }

  public record CreateOrderProductRequest(
      @Schema(example = "15") @NotNull Long id,
      @Schema(example = "1") @NotNull @Positive Integer unit) {}
}
