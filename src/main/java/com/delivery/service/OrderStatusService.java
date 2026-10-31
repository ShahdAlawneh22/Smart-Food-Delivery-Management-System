
package com.delivery.service;

import java.sql.SQLException;
import java.util.Objects;

import com.delivery.domain.OrderStatus;
import com.delivery.persistence.OrderRepository;

/**
 * Provides the order status service component of the Smart Food Delivery Management System.
 */
public class OrderStatusService {

    private final OrderRepository orderRepository;
    private final NotificationService notificationService;
    private final OrderEventPublisher eventPublisher;

    // Default constructor
    /**
     * Creates a order status service instance.
     */
    public OrderStatusService() {
        this(
                new OrderRepository(),
                new ConsoleNotificationService(),
                new OrderEventPublisher()
        );
    }

    // Keep the old constructor for existing tests
    /**
     * Creates a order status service instance.
     *
     * @param orderRepository the order repository value
     * @param notificationService the notification service value
     */
    public OrderStatusService(
            OrderRepository orderRepository,
            NotificationService notificationService) {

        this(
                orderRepository,
                notificationService,
                new OrderEventPublisher()
        );
    }

    // Constructor with Observer Pattern support
    /**
     * Creates a order status service instance.
     *
     * @param orderRepository the order repository value
     * @param notificationService the notification service value
     * @param eventPublisher the event publisher value
     */
    public OrderStatusService(
            OrderRepository orderRepository,
            NotificationService notificationService,
            OrderEventPublisher eventPublisher) {

        this.orderRepository = Objects.requireNonNull(
                orderRepository,
                "OrderRepository cannot be null"
        );

        this.notificationService = Objects.requireNonNull(
                notificationService,
                "NotificationService cannot be null"
        );

        this.eventPublisher = Objects.requireNonNull(
                eventPublisher,
                "OrderEventPublisher cannot be null"
        );
    }

    /**
     * Updates order status.
     *
     * @param orderId the order id value
     * @param customerId the customer id value
     * @param newStatus the new status value
     * @return the result of this operation
     */
    public boolean updateOrderStatus(
            int orderId,
            int customerId,
            OrderStatus newStatus) {

        if (orderId <= 0 || customerId <= 0) {
            throw new IllegalArgumentException(
                    "Order ID and Customer ID must be positive"
            );
        }

        Objects.requireNonNull(
                newStatus,
                "New order status cannot be null"
        );

        boolean updated;

        try {
            updated = orderRepository.updateOrderStatus(
                    orderId,
                    customerId,
                    newStatus
            );

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to update order status",
                    e
            );
        }

        if (updated) {

            // Existing console / notification functionality
            try {
                notificationService.notifyCustomer(
                        customerId,
                        "Your order #" + orderId
                        + " is now " + newStatus.name()
                );
            } catch (RuntimeException e) {
                System.err.println(
                        "Notification failed: " + e.getMessage()
                );
            }

            // Observer Pattern - publish the order event
            try {
                eventPublisher.publishEvent(
                        orderId,
                        customerId,
                        newStatus.name()
                );
            } catch (RuntimeException e) {
                System.err.println(
                        "Order event notification failed: "
                        + e.getMessage()
                );
            }
        }

        return updated;
    }
}
