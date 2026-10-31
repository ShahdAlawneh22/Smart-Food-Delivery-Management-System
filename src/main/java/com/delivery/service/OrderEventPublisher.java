
package com.delivery.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Provides the order event publisher component of the Smart Food Delivery Management System.
 */
public class OrderEventPublisher {

    /**
     * Creates a OrderEventPublisher instance.
     */
    public OrderEventPublisher() {
    }


    private final List<OrderObserver> observers = new ArrayList<>();

    // Register an observer
    /**
     * Adds observer.
     *
     * @param observer the observer value
     */
    public void addObserver(OrderObserver observer) {
        Objects.requireNonNull(observer, "Observer cannot be null");

        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    // Remove an observer
    /**
     * Removes observer.
     *
     * @param observer the observer value
     */
    public void removeObserver(OrderObserver observer) {
        observers.remove(observer);
    }

    // Notify all registered observers
    /**
     * Performs the publish event operation.
     *
     * @param orderId the order id value
     * @param customerId the customer id value
     * @param eventType the event type value
     */
    public void publishEvent(
            int orderId,
            int customerId,
            String eventType) {

        if (orderId <= 0 || customerId <= 0) {
            throw new IllegalArgumentException(
                    "Order ID and Customer ID must be positive");
        }

        if (eventType == null || eventType.isBlank()) {
            throw new IllegalArgumentException(
                    "Event type cannot be empty");
        }

        for (OrderObserver observer : List.copyOf(observers)) {
            observer.onOrderEvent(
                    orderId,
                    customerId,
                    eventType
            );
        }
    }
}
