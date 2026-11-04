package com.delivery.domain;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Describes the route distance and item quantity a driver must be able to serve.
 *
 * <p>Vehicle subclasses evaluate these values polymorphically when a strategy
 * selects a driver.</p>
 */
public final class DeliveryRequirements {

    /** Requested route distance, in kilometers. */
    private final BigDecimal deliveryDistanceKm;

    /** Total quantity of items in the order. */
    private final int itemCount;

    /**
     * Creates validated delivery requirements.
     *
     * @param deliveryDistanceKm requested route distance in kilometers
     * @param itemCount total item quantity
     * @throws NullPointerException if the route distance is null
     * @throws IllegalArgumentException if the distance or item count is negative
     */
    public DeliveryRequirements(
            BigDecimal deliveryDistanceKm,
            int itemCount) {
        this.deliveryDistanceKm = Objects.requireNonNull(
                deliveryDistanceKm,
                "Delivery distance cannot be null");
        if (deliveryDistanceKm.signum() < 0 || itemCount < 0) {
            throw new IllegalArgumentException(
                    "Delivery requirements cannot be negative");
        }
        this.itemCount = itemCount;
    }

    /**
     * Returns the route distance.
     *
     * @return route distance in kilometers
     */
    public BigDecimal getDeliveryDistanceKm() {
        return deliveryDistanceKm;
    }

    /**
     * Returns the total item quantity.
     *
     * @return item count
     */
    public int getItemCount() {
        return itemCount;
    }
}
