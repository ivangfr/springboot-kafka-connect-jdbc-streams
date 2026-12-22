package com.ivanfranchin.storeapi.order;

import com.ivanfranchin.storeapi.customer.CustomerService;
import com.ivanfranchin.storeapi.customer.model.Customer;
import com.ivanfranchin.storeapi.order.dto.CreateOrderRequest;
import com.ivanfranchin.storeapi.order.dto.UpdateOrderRequest;
import com.ivanfranchin.storeapi.order.exception.OrderNotFoundException;
import com.ivanfranchin.storeapi.order.model.Order;
import com.ivanfranchin.storeapi.product.ProductService;
import com.ivanfranchin.storeapi.product.model.Product;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
public class OrderService {

  private final OrderRepository orderRepository;
  private final CustomerService customerService;
  private final ProductService productService;

  @Transactional(readOnly = true)
  public List<Order> getAllOrders() {
    return orderRepository.findAllWithDetails();
  }

  @Transactional(readOnly = true)
  public Order validateAndGetOrderById(String id) {
    return orderRepository
        .findWithDetailsById(id)
        .orElseThrow(() -> new OrderNotFoundException(id));
  }

  @Transactional
  public Order createOrder(CreateOrderRequest createOrderRequest) {
    Customer customer = customerService.validateAndGetCustomerById(createOrderRequest.customerId());
    Map<Long, Product> productsById = new LinkedHashMap<>();
    for (CreateOrderRequest.CreateOrderProductRequest productRequest :
        createOrderRequest.products()) {
      productsById.computeIfAbsent(productRequest.id(), productService::validateAndGetProductById);
    }
    return orderRepository.save(createOrderRequest.toDomain(customer, productsById));
  }

  @Transactional
  public Order updateOrder(String id, UpdateOrderRequest updateOrderRequest) {
    Order order = validateAndGetOrderById(id);
    updateOrderRequest.update(order);
    return orderRepository.save(order);
  }
}
