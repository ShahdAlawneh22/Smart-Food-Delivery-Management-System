
package com.delivery.service;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Applies a selected dynamic pricing strategy to a food subtotal.
 *
 * Delivery fees are calculated separately.
 */
public class PricingService {

    /**
     * Calculates the adjusted food price.
     *
     * @param foodSubtotal original food subtotal
     * @param strategy selected pricing strategy
     * @return adjusted food subtotal
     * @throws NullPointerException if either argument is null
     */
    public BigDecimal calculateFoodPrice(
            BigDecimal foodSubtotal,
            PricingStrategy strategy) {

        Objects.requireNonNull(
                foodSubtotal, "Food subtotal cannot be null");
        Objects.requireNonNull(
                strategy, "Pricing strategy cannot be null");

        return strategy.calculatePrice(foodSubtotal);
    }
}
