
package com.delivery.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Order {

    private final int id;
    private final int customerId;
    private final int restaurantId;
    private final List<OrderItem> items;
    private OrderStatus status;

    // Existing constructor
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
    public Order(int customerId, int restaurantId,
                 List<OrderItem> items) {

        this(1, customerId, restaurantId, items);
    }

    public int getId() {
        return id;
    }

    public int getCustomerId() {
        return customerId;
    }

    public int getRestaurantId() {
        return restaurantId;
    }

    public List<OrderItem> getItems() {
        return List.copyOf(items);
    }

    public OrderStatus getStatus() {
        return status;
    }

    public double getTotal() {

        double total = 0;

        for (OrderItem item : items) {
            total += item.getSubtotal();
        }

        return total;
    }

    public boolean canCancel() {
        return status == OrderStatus.PENDING;
    }

    public void cancel() {

        if (!canCancel()) {
            throw new IllegalStateException(
                    "Only pending orders can be cancelled"
            );
        }

        status = OrderStatus.CANCELLED;
    }
}
