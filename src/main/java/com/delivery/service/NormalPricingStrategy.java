
package com.delivery.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Implements the normal pricing strategy.
 * No surcharge or discount is applied.
 */
public class NormalPricingStrategy implements PricingStrategy {

    /**
     * Returns the original amount without pricing adjustments.
     *
     * @param baseAmount the original non-negative price
     * @return the normal price rounded to two decimal places
     * @throws IllegalArgumentException if the amount is negative
     */
    @Override
    public BigDecimal calculatePrice(BigDecimal baseAmount) {

        Objects.requireNonNull(baseAmount,
                "Base amount cannot be null");

        if (baseAmount.signum() < 0) {
            throw new IllegalArgumentException(
                    "Base amount cannot be negative");
        }

        return baseAmount.setScale(
                2, RoundingMode.HALF_UP);
    }
}
