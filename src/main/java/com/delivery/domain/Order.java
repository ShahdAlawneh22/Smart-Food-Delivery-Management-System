
package com.delivery.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Provides the order component of the Smart Food Delivery Management System.
 */
public class Order {

    private final int id;
    private final int customerId;
    private final int restaurantId;
    private final List<OrderItem> items;
    private OrderStatus status;

    /** Returns the polymorphic order type; legacy Order instances are standard orders.
     * @return order type */
    public OrderType getOrderType() { return OrderType.STANDARD; }

    /** Returns the additional express delivery charge.
     * @return zero for non-express orders */
    public BigDecimal getExpressFee() { return BigDecimal.ZERO; }

    /** Returns the scheduled delivery time when present.
     * @return scheduled time, or null for non-scheduled orders */
    public LocalDateTime getScheduledDeliveryTime() { return null; }

    // Existing constructor
    /**
     * Creates a order instance.
     *
     * @param id the id value
     * @param customerId the customer id value
     * @param restaurantId the restaurant id value
     * @param items the items value
     */
    public Order(int id, int customerId, int restaurantId,
                 List<OrderItem> items) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Order ID must be positive"
            );
        }

        if (customerId <= 0) {
            throw new IllegalArgumentException(
                    "Customer ID must be positive"
            );
        }

        if (restaurantId <= 0) {
            throw new IllegalArgumentException(
                    "Restaurant ID must be positive"
            );
        }

        Objects.requireNonNull(
                items,
                "Order items cannot be null"
        );

        if (items.isEmpty()) {
            throw new IllegalArgumentException(
                    "Order must contain at least one item"
            );
        }

        for (OrderItem item : items) {

            if (item == null) {
                throw new IllegalArgumentException(
                        "Order cannot contain null items"
                );
            }

            if (item.getMenuItem().getRestaurantId()
                    != restaurantId) {

                throw new IllegalArgumentException(
                        "All menu items must belong "
                        + "to the selected restaurant"
                );
            }
        }

        this.id = id;
        this.customerId = customerId;
        this.restaurantId = restaurantId;
        this.items = new ArrayList<>(items);
        this.status = OrderStatus.PENDING;
    }

    // New constructor for orders created through the GUI
    /**
     * Creates a order instance.
     *
     * @param customerId the customer id value
     * @param restaurantId the restaurant id value
     * @param items the items value
     */
    public Order(int customerId, int restaurantId,
                 List<OrderItem> items) {

        this(1, customerId, restaurantId, items);
    }

    /**
     * Returns the id.
     *
     * @return the result of this operation
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the customer id.
     *
     * @return the result of this operation
     */
    public int getCustomerId() {
        return customerId;
    }

    /**
     * Returns the restaurant id.
     *
     * @return the result of this operation
     */
    public int getRestaurantId() {
        return restaurantId;
    }

    /**
     * Returns the items.
     *
     * @return the result of this operation
     */
    public List<OrderItem> getItems() {
        return List.copyOf(items);
    }

    /**
     * Returns the status.
     *
     * @return the result of this operation
     */
    public OrderStatus getStatus() {
        return status;
    }

    /**
     * Returns the total.
     *
     * @return the result of this operation
     */
    public double getTotal() {

        double total = 0;

        for (OrderItem item : items) {
            total += item.getSubtotal();
        }

        return total;
    }

    /**
     * Checks whether the operation can cancel.
     *
     * @return the result of this operation
     */
    public boolean canCancel() {
        return status == OrderStatus.PENDING;
    }

    /**
     * Checks whether the operation can cel.
     */
    public void cancel() {

        if (!canCancel()) {
            throw new IllegalStateException(
                    "Only pending orders can be cancelled"
            );
        }

        status = OrderStatus.CANCELLED;
    }
}
