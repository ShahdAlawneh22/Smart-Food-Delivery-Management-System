
package com.delivery.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Applies an additional charge for express delivery pricing.
 *
 * The default express surcharge is 30%.
 */
public class ExpressPricingStrategy implements PricingStrategy {

    private static final BigDecimal EXPRESS_MULTIPLIER =
            new BigDecimal("1.30");

    /**
     * Calculates the price with an express surcharge.
     *
     * @param baseAmount the original non-negative amount
     * @return the adjusted amount rounded to two decimal places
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

        return baseAmount.multiply(EXPRESS_MULTIPLIER)
                .setScale(2, RoundingMode.HALF_UP);
    }
}
