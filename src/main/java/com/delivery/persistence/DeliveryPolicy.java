
package com.delivery.persistence;

import java.math.BigDecimal;

/**
 * Provides the delivery policy component of the Smart Food Delivery Management System.
 */
public class DeliveryPolicy {

    private final String deliveryZone;
    private final BigDecimal minimumOrderValue;

    /**
     * Creates a delivery policy instance.
     *
     * @param deliveryZone the delivery zone value
     * @param minimumOrderValue the minimum order value value
     */
    public DeliveryPolicy(
            String deliveryZone,
            BigDecimal minimumOrderValue) {

        if (deliveryZone == null
                || deliveryZone.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Delivery zone cannot be empty"
            );
        }

        if (minimumOrderValue == null
                || minimumOrderValue.signum() < 0) {
            throw new IllegalArgumentException(
                    "Minimum order value cannot be negative"
            );
        }

        this.deliveryZone = deliveryZone.trim();
        this.minimumOrderValue = minimumOrderValue;
    }

    /**
     * Returns the delivery zone.
     *
     * @return the result of this operation
     */
    public String getDeliveryZone() {
        return deliveryZone;
    }

    /**
     * Returns the minimum order value.
     *
     * @return the result of this operation
     */
    public BigDecimal getMinimumOrderValue() {
        return minimumOrderValue;
    }
}
