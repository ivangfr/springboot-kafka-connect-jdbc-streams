package com.ivanfranchin.storeapi.order.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.ivanfranchin.storeapi.order.model.Order;
import com.ivanfranchin.storeapi.order.model.OrderStatus;
import com.ivanfranchin.storeapi.order.model.PaymentType;
import org.junit.jupiter.api.Test;

class UpdateOrderRequestTests {

  @Test
  void testUpdateChangesProvidedPaymentTypeAndStatus() {
    Order order = order(PaymentType.BITCOIN, OrderStatus.OPEN);

    new UpdateOrderRequest(PaymentType.CASH, OrderStatus.PAYED).update(order);

    assertThat(order.getPaymentType()).isEqualTo(PaymentType.CASH);
    assertThat(order.getStatus()).isEqualTo(OrderStatus.PAYED);
  }

  @Test
  void testUpdateKeepsExistingValueWhenFieldIsNull() {
    Order order = order(PaymentType.BITCOIN, OrderStatus.OPEN);

    new UpdateOrderRequest(null, OrderStatus.CANCELLED).update(order);

    assertThat(order.getPaymentType()).isEqualTo(PaymentType.BITCOIN);
    assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
  }

  private Order order(PaymentType paymentType, OrderStatus status) {
    Order order = new Order();
    order.setPaymentType(paymentType);
    order.setStatus(status);
    return order;
  }
}
