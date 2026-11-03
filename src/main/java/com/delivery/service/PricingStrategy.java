
package com.delivery.service;

import java.math.BigDecimal;

/**
 * Defines a pricing strategy for the Smart Food
 * Delivery Management System.
 *
 * Implementations calculate a price according to
 * the selected pricing policy.
 */
public interface PricingStrategy {

    /**
     * Applies the pricing strategy to a base amount.
     *
     * @param baseAmount the original non-negative amount
     * @return the calculated amount after pricing adjustments
     */
    BigDecimal calculatePrice(BigDecimal baseAmount);
}
