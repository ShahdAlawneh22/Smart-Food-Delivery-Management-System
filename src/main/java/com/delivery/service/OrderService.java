
package com.delivery.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Objects;

import com.delivery.domain.Order;
import com.delivery.persistence.DeliveryPolicy;
import com.delivery.persistence.OrderRepository;
import com.delivery.persistence.RestaurantRepository;

/**
 * Provides the order service component of the Smart Food Delivery Management System.
 */
public class OrderService {

    private final OrderRepository orderRepository;
    private final RestaurantRepository restaurantRepository;
    private final OrderEventPublisher eventPublisher;

    // Default constructor - used by GUI
    /**
     * Creates a order service instance.
     */
    public OrderService() {
        this(
                new OrderRepository(),
                new RestaurantRepository(),
                new OrderEventPublisher()
        );
    }

    // Constructor for compatibility with existing code
    /**
     * Creates a order service instance.
     *
     * @param orderRepository the order repository value
     */
    public OrderService(OrderRepository orderRepository) {
        this(
                orderRepository,
                new RestaurantRepository(),
                new OrderEventPublisher()
        );
    }

    // Constructor for compatibility with existing Mockito tests
    /**
     * Creates a order service instance.
     *
     * @param orderRepository the order repository value
     * @param restaurantRepository the restaurant repository value
     */
    public OrderService(
            OrderRepository orderRepository,
            RestaurantRepository restaurantRepository) {

        this(
                orderRepository,
                restaurantRepository,
                new OrderEventPublisher()
        );
    }

    // Constructor for Observer Pattern
    /**
     * Creates a order service instance.
     *
     * @param orderRepository the order repository value
     * @param restaurantRepository the restaurant repository value
     * @param eventPublisher the event publisher value
     */
    public OrderService(
            OrderRepository orderRepository,
            RestaurantRepository restaurantRepository,
            OrderEventPublisher eventPublisher) {

        this.orderRepository = Objects.requireNonNull(
                orderRepository,
                "OrderRepository cannot be null"
        );

        this.restaurantRepository = Objects.requireNonNull(
                restaurantRepository,
                "RestaurantRepository cannot be null"
        );

        this.eventPublisher = Objects.requireNonNull(
                eventPublisher,
                "OrderEventPublisher cannot be null"
        );
    }

    // US2.4 - Cancel only a customer's own pending order
    /**
     * Checks whether the operation can cel order.
     *
     * @param orderId the order id value
     * @param customerId the customer id value
     * @return the result of this operation
     */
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
            boolean cancelled = orderRepository.cancelOrder(
                    orderId, customerId
            );

            if (cancelled) {
                publishSafely(orderId, customerId, "CANCELLED");
            }

            return cancelled;

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to cancel order in database", e
            );
        }
    }

    // US2.3 - Validate delivery policies
    /**
     * Performs the validate delivery policy operation.
     *
     * @param order the order value
     * @param deliveryZone the delivery zone value
     * @param deliveryAddress the delivery address value
     * @param policy the policy value
     */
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
    /**
     * Creates order.
     *
     * @param order the order value
     * @param deliveryZone the delivery zone value
     * @param deliveryAddress the delivery address value
     * @return the result of this operation
     */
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
            DeliveryPolicy policy =
                    restaurantRepository.getDeliveryPolicy(
                            order.getRestaurantId()
                    );

            validateDeliveryPolicy(
                    order,
                    deliveryZone,
                    deliveryAddress,
                    policy
            );

            int savedOrderId = orderRepository.saveOrder(
                    order,
                    deliveryZone.trim(),
                    deliveryAddress.trim()
            );

            if (savedOrderId > 0) {
                publishSafely(
                        savedOrderId,
                        order.getCustomerId(),
                        "ORDER_PLACED"
                );
            }

            return savedOrderId;

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to create order in database", e
            );
        }
    }

    /**
     * Creates an order with a distance-based delivery fee.
     *
     * @param order the customer order
     * @param deliveryZone the selected delivery zone
     * @param deliveryAddress the delivery address
     * @param distanceKm delivery distance in kilometers
     * @return the generated order ID
     * @throws IllegalArgumentException if the distance or
     *         delivery information is invalid
     * @throws IllegalStateException if saving the order fails
     */
    public int createOrder(
            Order order,
            String deliveryZone,
            String deliveryAddress,
            BigDecimal distanceKm) {

        if (order == null) {
            throw new IllegalArgumentException(
                    "Order cannot be null");
        }

        if (distanceKm == null
                || distanceKm.signum() < 0) {
            throw new IllegalArgumentException(
                    "Delivery distance cannot be negative or null");
        }

        try {
            DeliveryPolicy policy =
                    restaurantRepository.getDeliveryPolicy(
                            order.getRestaurantId());

            validateDeliveryPolicy(
                    order,
                    deliveryZone,
                    deliveryAddress,
                    policy);

            DeliveryCostService deliveryCostService =
                    new DeliveryCostService();

            BigDecimal deliveryFee =
                    deliveryCostService.calculateDeliveryFee(
                            distanceKm);

            int savedOrderId = orderRepository.saveOrder(
                    order,
                    deliveryZone.trim(),
                    deliveryAddress.trim(),
                    distanceKm,
                    deliveryFee);

            if (savedOrderId > 0) {
                publishSafely(
                        savedOrderId,
                        order.getCustomerId(),
                        "ORDER_PLACED");
            }

            return savedOrderId;

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to create order in database", e);
        }
    }

    // Notification failures must not undo a saved order
    private void publishSafely(
            int orderId,
            int customerId,
            String eventType) {

        try {
            eventPublisher.publishEvent(
                    orderId,
                    customerId,
                    eventType
            );

        } catch (RuntimeException e) {
            System.err.println(
                    "Order notification failed: "
                    + e.getMessage()
            );
        }
    }
}
