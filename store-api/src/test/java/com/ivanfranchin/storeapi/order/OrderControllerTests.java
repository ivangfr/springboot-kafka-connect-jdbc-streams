package com.ivanfranchin.storeapi.order;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ivanfranchin.storeapi.customer.model.Customer;
import com.ivanfranchin.storeapi.order.dto.CreateOrderRequest;
import com.ivanfranchin.storeapi.order.dto.UpdateOrderRequest;
import com.ivanfranchin.storeapi.order.exception.OrderNotFoundException;
import com.ivanfranchin.storeapi.order.model.Order;
import com.ivanfranchin.storeapi.order.model.OrderProduct;
import com.ivanfranchin.storeapi.order.model.OrderStatus;
import com.ivanfranchin.storeapi.order.model.PaymentType;
import com.ivanfranchin.storeapi.product.model.Product;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.json.JsonMapper;

@WebMvcTest(OrderController.class)
class OrderControllerTests {

  private static final String API_ORDERS_URL = "/api/orders";
  private static final String API_ORDER_ID_URL = "/api/orders/{id}";
  private static final UUID ORDER_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

  @Autowired private MockMvc mockMvc;
  @Autowired private JsonMapper jsonMapper;
  @MockitoBean private OrderService orderService;

  @Test
  void testGetAllOrdersReturnsOrders() throws Exception {
    Order order = order(PaymentType.BITCOIN, OrderStatus.OPEN);
    given(orderService.getAllOrders()).willReturn(List.of(order));

    mockMvc
        .perform(get(API_ORDERS_URL))
        .andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$", hasSize(1)))
        .andExpect(jsonPath("$[0].id", is(ORDER_ID.toString())))
        .andExpect(jsonPath("$[0].customerId", is(2)))
        .andExpect(jsonPath("$[0].products", hasSize(1)));
  }

  @Test
  void testGetOrderReturns404WhenNotFound() throws Exception {
    given(orderService.validateAndGetOrderById(ORDER_ID.toString()))
        .willThrow(new OrderNotFoundException(ORDER_ID.toString()));

    mockMvc.perform(get(API_ORDER_ID_URL, ORDER_ID)).andExpect(status().isNotFound());
  }

  @Test
  void testCreateOrderReturns201WithCreatedOrder() throws Exception {
    Order order = order(PaymentType.BITCOIN, OrderStatus.OPEN);
    given(orderService.createOrder(any(CreateOrderRequest.class))).willReturn(order);

    CreateOrderRequest request =
        new CreateOrderRequest(
            2L,
            PaymentType.BITCOIN,
            OrderStatus.OPEN,
            List.of(new CreateOrderRequest.CreateOrderProductRequest(5L, 1)));
    mockMvc
        .perform(
            post(API_ORDERS_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request)))
        .andExpect(status().isCreated())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.id", is(ORDER_ID.toString())))
        .andExpect(jsonPath("$.customerId", is(2)))
        .andExpect(jsonPath("$.paymentType", is("BITCOIN")))
        .andExpect(jsonPath("$.status", is("OPEN")))
        .andExpect(jsonPath("$.products", hasSize(1)))
        .andExpect(jsonPath("$.products[0].id", is(5)))
        .andExpect(jsonPath("$.products[0].unit", is(1)));

    verify(orderService).createOrder(any(CreateOrderRequest.class));
  }

  @Test
  void testCreateOrderReturns400WhenProductsAreEmpty() throws Exception {
    CreateOrderRequest request =
        new CreateOrderRequest(2L, PaymentType.BITCOIN, OrderStatus.OPEN, List.of());

    mockMvc
        .perform(
            post(API_ORDERS_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest());

    verify(orderService, never()).createOrder(any(CreateOrderRequest.class));
  }

  @Test
  void testUpdateOrderReturns200WithUpdatedOrder() throws Exception {
    Order updated = order(PaymentType.CASH, OrderStatus.PAYED);
    given(orderService.updateOrder(eq(ORDER_ID.toString()), any(UpdateOrderRequest.class)))
        .willReturn(updated);

    UpdateOrderRequest request = new UpdateOrderRequest(PaymentType.CASH, OrderStatus.PAYED);
    mockMvc
        .perform(
            patch(API_ORDER_ID_URL, ORDER_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id", is(ORDER_ID.toString())))
        .andExpect(jsonPath("$.paymentType", is("CASH")))
        .andExpect(jsonPath("$.status", is("PAYED")));
  }

  private Order order(PaymentType paymentType, OrderStatus status) {
    Customer customer = new Customer();
    customer.setId(2L);
    Product product = new Product();
    product.setId(5L);
    product.setName("MacBook Pro");
    product.setPrice("2500");
    Order order = new Order();
    order.setId(ORDER_ID.toString());
    order.setCustomer(customer);
    order.setPaymentType(paymentType);
    order.setStatus(status);
    OrderProduct orderProduct = new OrderProduct();
    orderProduct.setOrder(order);
    orderProduct.setProduct(product);
    orderProduct.setUnit(1);
    order.getOrderProducts().add(orderProduct);
    return order;
  }
}
