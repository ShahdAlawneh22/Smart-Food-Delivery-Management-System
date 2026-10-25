
package com.delivery.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Objects;

import com.delivery.domain.Order;
import com.delivery.persistence.DeliveryPolicy;
import com.delivery.persistence.OrderRepository;
import com.delivery.persistence.RestaurantRepository;

public class OrderService {

    private final OrderRepository orderRepository;
    private final RestaurantRepository restaurantRepository;

    // Default constructor - used by GUI
    public OrderService() {
        this(
                new OrderRepository(),
                new RestaurantRepository()
        );
    }

    // Constructor for compatibility with existing code
    public OrderService(OrderRepository orderRepository) {
        this(
                orderRepository,
                new RestaurantRepository()
        );
    }

    // Constructor for Mockito unit tests
    public OrderService(
            OrderRepository orderRepository,
            RestaurantRepository restaurantRepository) {

        this.orderRepository =
                Objects.requireNonNull(
                        orderRepository,
                        "OrderRepository cannot be null"
                );

        this.restaurantRepository =
                Objects.requireNonNull(
                        restaurantRepository,
                        "RestaurantRepository cannot be null"
                );
    }

    // Legacy order creation - temporary compatibility
    @Deprecated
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

    // Legacy cancellation - temporary compatibility
    @Deprecated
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

    // US2.4 - Cancel only a customer's own pending order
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

    // US2.3 - Validate delivery policies
    public void validateDeliveryPolicy(
            Order order,
            String deliveryZone,
            String deliveryAddress,
            DeliveryPolicy policy) {

        if (order == null) {
            throw new IllegalArgumentException(
                    "Order cannot be null"
            );
        }

        if (policy == null) {
            throw new IllegalArgumentException(
                    "Restaurant delivery policy is unavailable"
            );
        }

        // Validate delivery zone
        if (deliveryZone == null
                || deliveryZone.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Delivery zone cannot be empty"
            );
        }

        if (!policy.getDeliveryZone().equalsIgnoreCase(
                deliveryZone.trim())) {

            throw new IllegalArgumentException(
                    "Restaurant does not deliver to this zone"
            );
        }

        // Validate delivery address
        if (deliveryAddress == null
                || deliveryAddress.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Delivery address cannot be empty"
            );
        }

        String address = deliveryAddress.trim();

        if (address.length() < 10
                || !address.contains(",")) {

            throw new IllegalArgumentException(
                    "Delivery address must include street "
                    + "and building details separated by a comma"
            );
        }

        String[] parts = address.split(",");

        if (parts.length < 2
                || parts[0].trim().isEmpty()
                || parts[1].trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Invalid delivery address"
            );
        }

        // Validate minimum order value
        BigDecimal total = BigDecimal.valueOf(
                order.getTotal()
        );

        if (total.compareTo(
                policy.getMinimumOrderValue()) < 0) {

            throw new IllegalArgumentException(
                    "Order total is below the minimum order value"
            );
        }
    }

    // US2.3 - Create order with delivery validation
    public int createOrder(
            Order order,
            String deliveryZone,
            String deliveryAddress) {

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
            // Read restaurant policy from database
            DeliveryPolicy policy =
                    restaurantRepository.getDeliveryPolicy(
                            order.getRestaurantId()
                    );

            // Validate delivery zone, address and total
            validateDeliveryPolicy(
                    order,
                    deliveryZone,
                    deliveryAddress,
                    policy
            );

            // Save only after successful validation
            return orderRepository.saveOrder(
                    order,
                    deliveryZone.trim(),
                    deliveryAddress.trim()
            );

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to create order in database", e
            );
        }
    }
}
