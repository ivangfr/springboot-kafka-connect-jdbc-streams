package com.ivanfranchin.storeapi.order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import com.ivanfranchin.storeapi.customer.CustomerService;
import com.ivanfranchin.storeapi.customer.exception.CustomerNotFoundException;
import com.ivanfranchin.storeapi.customer.model.Customer;
import com.ivanfranchin.storeapi.order.dto.CreateOrderRequest;
import com.ivanfranchin.storeapi.order.dto.UpdateOrderRequest;
import com.ivanfranchin.storeapi.order.exception.OrderNotFoundException;
import com.ivanfranchin.storeapi.order.model.Order;
import com.ivanfranchin.storeapi.order.model.OrderProduct;
import com.ivanfranchin.storeapi.order.model.OrderStatus;
import com.ivanfranchin.storeapi.order.model.PaymentType;
import com.ivanfranchin.storeapi.product.ProductService;
import com.ivanfranchin.storeapi.product.exception.ProductNotFoundException;
import com.ivanfranchin.storeapi.product.model.Product;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(SpringExtension.class)
@Import(OrderService.class)
class OrderServiceTests {

  @Autowired private OrderService orderService;
  @MockitoBean private OrderRepository orderRepository;
  @MockitoBean private CustomerService customerService;
  @MockitoBean private ProductService productService;

  @Test
  void testCreateOrderValidatesCustomerAndEachProductOnceThenSavesOrder() {
    Customer customer = customer(2L);
    Product product = product(5L);
    given(customerService.validateAndGetCustomerById(2L)).willReturn(customer);
    given(productService.validateAndGetProductById(5L)).willReturn(product);
    given(orderRepository.save(any(Order.class)))
        .willAnswer(invocation -> invocation.getArgument(0, Order.class));

    CreateOrderRequest request =
        new CreateOrderRequest(
            2L,
            PaymentType.BITCOIN,
            OrderStatus.OPEN,
            List.of(
                new CreateOrderRequest.CreateOrderProductRequest(5L, 1),
                new CreateOrderRequest.CreateOrderProductRequest(5L, 2)));
    Order order = orderService.createOrder(request);

    assertThat(UUID.fromString(order.getId())).isNotNull();
    assertThat(order.getCustomer()).isSameAs(customer);
    assertThat(order.getPaymentType()).isEqualTo(PaymentType.BITCOIN);
    assertThat(order.getStatus()).isEqualTo(OrderStatus.OPEN);
    assertThat(order.getOrderProducts()).hasSize(1);
    OrderProduct orderProduct = order.getOrderProducts().iterator().next();
    assertThat(orderProduct.getOrder()).isSameAs(order);
    assertThat(orderProduct.getProduct()).isSameAs(product);
    assertThat(orderProduct.getUnit()).isEqualTo(3);

    verify(productService, times(1)).validateAndGetProductById(5L);
    verify(orderRepository).save(order);
  }

  @Test
  void testCreateOrderStopsWhenCustomerIsNotFound() {
    given(customerService.validateAndGetCustomerById(2L))
        .willThrow(new CustomerNotFoundException(2L));
    CreateOrderRequest request =
        new CreateOrderRequest(
            2L,
            PaymentType.BITCOIN,
            OrderStatus.OPEN,
            List.of(new CreateOrderRequest.CreateOrderProductRequest(5L, 1)));

    assertThatThrownBy(() -> orderService.createOrder(request))
        .isInstanceOf(CustomerNotFoundException.class)
        .hasMessageContaining("2");

    verifyNoInteractions(productService, orderRepository);
  }

  @Test
  void testCreateOrderStopsWhenProductIsNotFound() {
    given(customerService.validateAndGetCustomerById(2L)).willReturn(customer(2L));
    given(productService.validateAndGetProductById(5L)).willThrow(new ProductNotFoundException(5L));
    CreateOrderRequest request =
        new CreateOrderRequest(
            2L,
            PaymentType.BITCOIN,
            OrderStatus.OPEN,
            List.of(new CreateOrderRequest.CreateOrderProductRequest(5L, 1)));

    assertThatThrownBy(() -> orderService.createOrder(request))
        .isInstanceOf(ProductNotFoundException.class)
        .hasMessageContaining("5");

    verify(orderRepository, never()).save(any(Order.class));
  }

  @Test
  void testUpdateOrderUpdatesStatusAndPaymentTypeThenSavesOrder() {
    Order order = order("order-1", PaymentType.BITCOIN, OrderStatus.OPEN);
    given(orderRepository.findWithDetailsById("order-1")).willReturn(Optional.of(order));
    given(orderRepository.save(order)).willReturn(order);

    Order updated =
        orderService.updateOrder(
            "order-1", new UpdateOrderRequest(PaymentType.CASH, OrderStatus.PAYED));

    assertThat(updated.getPaymentType()).isEqualTo(PaymentType.CASH);
    assertThat(updated.getStatus()).isEqualTo(OrderStatus.PAYED);
    verify(orderRepository).save(order);
  }

  @Test
  void testUpdateOrderThrowsNotFoundWhenMissing() {
    given(orderRepository.findWithDetailsById("missing")).willReturn(Optional.empty());

    assertThatThrownBy(
            () ->
                orderService.updateOrder(
                    "missing", new UpdateOrderRequest(PaymentType.CASH, OrderStatus.PAYED)))
        .isInstanceOf(OrderNotFoundException.class)
        .hasMessageContaining("missing");

    verify(orderRepository, never()).save(any(Order.class));
  }

  private Customer customer(Long id) {
    Customer customer = new Customer();
    customer.setId(id);
    return customer;
  }

  private Product product(Long id) {
    Product product = new Product();
    product.setId(id);
    return product;
  }

  private Order order(String id, PaymentType paymentType, OrderStatus status) {
    Order order = new Order();
    order.setId(id);
    order.setCustomer(customer(2L));
    order.setPaymentType(paymentType);
    order.setStatus(status);
    return order;
  }
}
