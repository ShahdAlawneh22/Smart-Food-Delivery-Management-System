package com.delivery.domain;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/** An order scheduled for a future local delivery time. */
public class ScheduledOrder extends Order {
    private final LocalDateTime scheduledDeliveryTime;

    /** Creates a scheduled order using the system clock.
     * @param customerId customer identifier @param restaurantId restaurant identifier @param items order items @param scheduledDeliveryTime requested future delivery time */
    public ScheduledOrder(int customerId, int restaurantId, List<OrderItem> items,
            LocalDateTime scheduledDeliveryTime) {
        this(customerId, restaurantId, items, scheduledDeliveryTime, Clock.systemDefaultZone());
    }

    /** Creates a scheduled order using an injectable clock for reliable time validation.
     * @param customerId customer identifier @param restaurantId restaurant identifier @param items order items @param scheduledDeliveryTime requested future delivery time @param clock time source */
    public ScheduledOrder(int customerId, int restaurantId, List<OrderItem> items,
            LocalDateTime scheduledDeliveryTime, Clock clock) {
        super(customerId, restaurantId, items);
        this.scheduledDeliveryTime = Objects.requireNonNull(
                scheduledDeliveryTime, "Scheduled delivery time cannot be null");
        Objects.requireNonNull(clock, "Clock cannot be null");
        if (!scheduledDeliveryTime.isAfter(LocalDateTime.now(clock))) {
            throw new IllegalArgumentException("Scheduled delivery time must be in the future");
        }
    }

    /** Returns the scheduled order type. @return {@link OrderType#SCHEDULED} */
    @Override
    public OrderType getOrderType() { return OrderType.SCHEDULED; }

    /** Returns the requested future delivery time. @return delivery time */
    @Override
    public LocalDateTime getScheduledDeliveryTime() { return scheduledDeliveryTime; }
}
