
package com.delivery.persistence;

import java.math.BigDecimal;

public class DeliveryPolicy {

    private final String deliveryZone;
    private final BigDecimal minimumOrderValue;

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

    public String getDeliveryZone() {
        return deliveryZone;
    }

    public BigDecimal getMinimumOrderValue() {
        return minimumOrderValue;
    }
}
