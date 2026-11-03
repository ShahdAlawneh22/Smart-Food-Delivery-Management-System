
package com.delivery.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Applies a surcharge during peak hours.
 *
 * The default peak-hour surcharge is 20%.
 */
public class PeakHourPricingStrategy implements PricingStrategy {

    private static final BigDecimal PEAK_MULTIPLIER =
            new BigDecimal("1.20");

    /**
     * Calculates the price including the peak-hour surcharge.
     *
     * @param baseAmount the original non-negative amount
     * @return the adjusted price rounded to two decimal places
     * @throws IllegalArgumentException if the amount is negative
     */
    @Override
    public BigDecimal calculatePrice(BigDecimal baseAmount) {

        Objects.requireNonNull(
                baseAmount, "Base amount cannot be null");

        if (baseAmount.signum() < 0) {
            throw new IllegalArgumentException(
                    "Base amount cannot be negative");
        }

        return baseAmount.multiply(PEAK_MULTIPLIER)
                .setScale(2, RoundingMode.HALF_UP);
    }
}
