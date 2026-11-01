
package com.delivery.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Calculates delivery fees based on distance.
 */
public class DeliveryCostService {

    private final BigDecimal ratePerKm;

    /**
     * Creates the service with the default delivery rate.
     */
    public DeliveryCostService() {
        this(new BigDecimal("1.50"));
    }

    /**
     * Creates the service with a configurable rate.
     *
     * @param ratePerKm delivery price per kilometer
     */
    public DeliveryCostService(BigDecimal ratePerKm) {
        if (ratePerKm == null || ratePerKm.signum() < 0) {
            throw new IllegalArgumentException(
                    "Delivery rate cannot be negative or null");
        }

        this.ratePerKm = ratePerKm;
    }

    /**
     * Calculates the delivery fee.
     *
     * @param distanceKm delivery distance in kilometers
     * @return calculated delivery fee
     */
    public BigDecimal calculateDeliveryFee(
            BigDecimal distanceKm) {

        if (distanceKm == null || distanceKm.signum() < 0) {
            throw new IllegalArgumentException(
                    "Distance cannot be negative or null");
        }

        return distanceKm.multiply(ratePerKm)
                .setScale(2, RoundingMode.HALF_UP);
    }
}
