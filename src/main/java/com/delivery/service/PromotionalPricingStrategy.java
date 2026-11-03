
package com.delivery.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Applies a promotional discount to the base price.
 *
 * The default promotional discount is 15%.
 */
public class PromotionalPricingStrategy implements PricingStrategy {

    private static final BigDecimal PROMOTIONAL_MULTIPLIER =
            new BigDecimal("0.85");

    /**
     * Calculates the price after applying a 15% discount.
     *
     * @param baseAmount the original non-negative amount
     * @return the discounted price rounded to two decimal places
     * @throws IllegalArgumentException if the amount is negative
     * @throws NullPointerException if the amount is null
     */
    @Override
    public BigDecimal calculatePrice(BigDecimal baseAmount) {

        Objects.requireNonNull(
                baseAmount, "Base amount cannot be null");

        if (baseAmount.signum() < 0) {
            throw new IllegalArgumentException(
                    "Base amount cannot be negative");
        }

        return baseAmount.multiply(PROMOTIONAL_MULTIPLIER)
                .setScale(2, RoundingMode.HALF_UP);
    }
}
