package com.ivanfranchin.storeapi.order;

import com.ivanfranchin.storeapi.order.model.Order;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Order responses expose customer id and each product id, so these queries
 * eagerly fetch the whole graph in a single query. This avoids N+1 queries
 * and LazyInitializationException now that open-in-view is disabled.
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, String> {

    // Used by OrderService.getAllOrders() -> OrderController.getAllOrders().
    @EntityGraph(attributePaths = {"customer", "orderProducts", "orderProducts.product"})
    @Query("select o from Order o")
    List<Order> findAllWithDetails();

    // Used when fetching/updating a single order.
    @EntityGraph(attributePaths = {"customer", "orderProducts", "orderProducts.product"})
    @Query("select o from Order o where o.id = :id")
    Optional<Order> findWithDetailsById(@Param("id") String id);
}
