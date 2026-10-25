
package com.delivery.service;

import java.sql.SQLException;
import java.util.Objects;

import com.delivery.domain.Order;
import com.delivery.persistence.OrderRepository;

public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService() {
        this(new OrderRepository());
    }

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository =
                Objects.requireNonNull(orderRepository);
    }

    // Create a new order
    public int createOrder(Order order) {

        if (order == null) {
            throw new IllegalArgumentException(
                    "Order cannot be null"
            );
        }

        if (order.getItems().isEmpty()) {
            throw new IllegalArgumentException(
                    "Order must contain at least one item"
            );
        }

        try {
            return orderRepository.saveOrder(order);

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to save order to database", e
            );
        }
    }

    // Existing cancellation method
    // Kept for compatibility with existing tests
    public boolean cancelOrder(int orderId) {

        if (orderId <= 0) {
            throw new IllegalArgumentException(
                    "Order ID must be positive"
            );
        }

        try {
            return orderRepository.cancelOrder(orderId);

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to cancel order in database", e
            );
        }
    }

    // Cancel an order only if it belongs to the customer
    // and its current status is PENDING
    public boolean cancelOrder(int orderId, int customerId) {

        if (orderId <= 0) {
            throw new IllegalArgumentException(
                    "Order ID must be positive"
            );
        }

        if (customerId <= 0) {
            throw new IllegalArgumentException(
                    "Customer ID must be positive"
            );
        }

        try {
            return orderRepository.cancelOrder(
                    orderId, customerId
            );

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to cancel order in database", e
            );
        }
    }
}
