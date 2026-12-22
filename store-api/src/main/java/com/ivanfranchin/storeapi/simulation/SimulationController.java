package com.ivanfranchin.storeapi.simulation;

import com.ivanfranchin.storeapi.customer.CustomerService;
import com.ivanfranchin.storeapi.customer.model.Customer;
import com.ivanfranchin.storeapi.order.OrderService;
import com.ivanfranchin.storeapi.order.model.Order;
import com.ivanfranchin.storeapi.order.model.OrderStatus;
import com.ivanfranchin.storeapi.order.model.PaymentType;
import com.ivanfranchin.storeapi.product.ProductService;
import com.ivanfranchin.storeapi.product.model.Product;
import com.ivanfranchin.storeapi.simulation.dto.RandomOrdersRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/simulation")
public class SimulationController {

    @Value("${simulation.orders.total}")
    private Integer defaultTotal;

    @Value("${simulation.orders.sleep}")
    private Integer defaultSleep;

    private final CustomerService customerService;
    private final ProductService productService;
    private final OrderService orderService;

    @PostMapping("/orders")
    public List<String> createRandomOrders(@Valid @RequestBody RandomOrdersRequest randomOrdersRequest) {
        int total = randomOrdersRequest.total() == null ? defaultTotal : randomOrdersRequest.total();
        int sleep = randomOrdersRequest.sleep() == null ? defaultSleep : randomOrdersRequest.sleep();

        log.info("## Running order simulation - total: {}, sleep: {}", total, sleep);

        List<Customer> customers = customerService.getAllCustomers();
        List<Product> products = productService.getAllProducts();
        if (customers.isEmpty() || products.isEmpty()) {
            throw new IllegalStateException("Cannot run order simulation without customers and products");
        }

        ThreadLocalRandom random = ThreadLocalRandom.current();
        PaymentType[] paymentTypes = PaymentType.values();
        OrderStatus[] orderStatuses = OrderStatus.values();

        List<String> orderIds = new ArrayList<>();
        boolean interrupted = false;
        for (int i = 0; i < total; i++) {
            PaymentType paymentType = paymentTypes[random.nextInt(paymentTypes.length)];
            OrderStatus status = orderStatuses[random.nextInt(orderStatuses.length)];
            Customer customer = customers.get(random.nextInt(customers.size()));

            Map<Long, Integer> productUnits = new LinkedHashMap<>();
            int numProducts = random.nextInt(3) + 1;
            for (int j = 0; j < numProducts; j++) {
                Product product = products.get(random.nextInt(products.size()));
                int unit = random.nextInt(3) + 1;
                productUnits.merge(product.getId(), unit, Integer::sum);
            }

            Order order = orderService.createOrder(customer.getId(), paymentType, status, productUnits);
            orderIds.add(order.getId());
            log.info("Order created: {}", order);

            try {
                Thread.sleep(sleep);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                interrupted = true;
                log.warn("## Order simulation interrupted after creating {} orders", orderIds.size());
                break;
            }
        }

        if (!interrupted) {
            log.info("## Order simulation finished successfully!");
        }
        return orderIds;
    }
}
