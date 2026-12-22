package com.ivanfranchin.storeapi.order;

import com.ivanfranchin.storeapi.customer.CustomerService;
import com.ivanfranchin.storeapi.order.dto.CreateOrderRequest;
import com.ivanfranchin.storeapi.order.dto.UpdateOrderRequest;
import com.ivanfranchin.storeapi.order.exception.OrderNotFoundException;
import com.ivanfranchin.storeapi.order.model.Order;
import com.ivanfranchin.storeapi.order.model.OrderProduct;
import com.ivanfranchin.storeapi.order.model.OrderStatus;
import com.ivanfranchin.storeapi.order.model.PaymentType;
import com.ivanfranchin.storeapi.product.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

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
        return orderRepository.findWithDetailsById(id).orElseThrow(() -> new OrderNotFoundException(id));
    }

    @Transactional
    public Order createOrder(CreateOrderRequest createOrderRequest) {
        Map<Long, Integer> productUnits = new LinkedHashMap<>();
        for (CreateOrderRequest.CreateOrderProductRequest p : createOrderRequest.products()) {
            productUnits.merge(p.id(), p.unit(), Integer::sum);
        }
        return createOrder(createOrderRequest.customerId(), createOrderRequest.paymentType(),
                createOrderRequest.status(), productUnits);
    }

    @Transactional
    public Order createOrder(Long customerId, PaymentType paymentType, OrderStatus status, Map<Long, Integer> productUnits) {
        Order order = new Order();
        order.setId(UUID.randomUUID().toString());
        order.setPaymentType(paymentType);
        order.setStatus(status);
        order.setCustomer(customerService.validateAndGetCustomerById(customerId));

        productUnits.forEach((productId, unit) -> {
            OrderProduct orderProduct = new OrderProduct();
            orderProduct.setOrder(order);
            orderProduct.setProduct(productService.validateAndGetProductById(productId));
            orderProduct.setUnit(unit);
            order.getOrderProducts().add(orderProduct);
        });
        return orderRepository.save(order);
    }

    @Transactional
    public Order updateOrder(String id, UpdateOrderRequest updateOrderRequest) {
        Order order = validateAndGetOrderById(id);
        Order.updateFrom(updateOrderRequest, order);
        return orderRepository.save(order);
    }
}
