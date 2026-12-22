package com.ivanfranchin.storeapi.order.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.ivanfranchin.storeapi.customer.model.Customer;
import com.ivanfranchin.storeapi.order.model.Order;
import com.ivanfranchin.storeapi.order.model.OrderProduct;
import com.ivanfranchin.storeapi.order.model.OrderStatus;
import com.ivanfranchin.storeapi.order.model.PaymentType;
import com.ivanfranchin.storeapi.product.model.Product;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class CreateOrderRequestTests {

  @Test
  void testToDomainCreatesOrderWithUuidAndMergesDuplicateProducts() {
    Customer customer = new Customer();
    customer.setId(2L);
    Product product5 = new Product();
    product5.setId(5L);
    Product product6 = new Product();
    product6.setId(6L);
    Map<Long, Product> productsById = new LinkedHashMap<>();
    productsById.put(5L, product5);
    productsById.put(6L, product6);
    CreateOrderRequest request =
        new CreateOrderRequest(
            2L,
            PaymentType.BITCOIN,
            OrderStatus.OPEN,
            List.of(
                new CreateOrderRequest.CreateOrderProductRequest(5L, 2),
                new CreateOrderRequest.CreateOrderProductRequest(6L, 1),
                new CreateOrderRequest.CreateOrderProductRequest(5L, 3)));

    Order order = request.toDomain(customer, productsById);

    assertThat(UUID.fromString(order.getId())).isNotNull();
    assertThat(order.getCustomer()).isSameAs(customer);
    assertThat(order.getPaymentType()).isEqualTo(PaymentType.BITCOIN);
    assertThat(order.getStatus()).isEqualTo(OrderStatus.OPEN);
    List<OrderProduct> orderProducts = new ArrayList<>(order.getOrderProducts());
    assertThat(orderProducts).hasSize(2);
    assertThat(orderProducts.get(0).getOrder()).isSameAs(order);
    assertThat(orderProducts.get(0).getProduct()).isSameAs(product5);
    assertThat(orderProducts.get(0).getUnit()).isEqualTo(5);
    assertThat(orderProducts.get(1).getOrder()).isSameAs(order);
    assertThat(orderProducts.get(1).getProduct()).isSameAs(product6);
    assertThat(orderProducts.get(1).getUnit()).isEqualTo(1);
  }

  @Test
  void testToDomainGeneratesDifferentUuidForEachOrder() {
    Customer customer = new Customer();
    customer.setId(2L);
    Product product = new Product();
    product.setId(5L);
    Map<Long, Product> productsById = Map.of(5L, product);
    CreateOrderRequest request =
        new CreateOrderRequest(
            2L,
            PaymentType.CASH,
            OrderStatus.PENDING,
            List.of(new CreateOrderRequest.CreateOrderProductRequest(5L, 1)));

    Order first = request.toDomain(customer, productsById);
    Order second = request.toDomain(customer, productsById);

    assertThat(first.getId()).isNotEqualTo(second.getId());
  }
}
