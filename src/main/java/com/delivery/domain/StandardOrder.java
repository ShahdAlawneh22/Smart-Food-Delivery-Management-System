package com.delivery.domain;

import java.util.List;

/** A normal order that follows the restaurant's standard delivery policy. */
public class StandardOrder extends Order {
    /** Creates a standard order. @param customerId customer identifier @param restaurantId restaurant identifier @param items order items */
    public StandardOrder(int customerId, int restaurantId, List<OrderItem> items) {
        super(customerId, restaurantId, items);
    }

    /** Returns the standard order type. @return {@link OrderType#STANDARD} */
    @Override
    public OrderType getOrderType() { return OrderType.STANDARD; }
}
