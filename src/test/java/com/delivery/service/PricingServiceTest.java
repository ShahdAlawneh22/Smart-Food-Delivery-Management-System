
package com.delivery.service;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/**
 * Tests the application of dynamic pricing strategies.
 */
class PricingServiceTest {

    private final PricingService pricingService =
            new PricingService();

    @Test
    void testNormalPricing() {
        assertEquals(
                new BigDecimal("20.00"),
                pricingService.calculateFoodPrice(
                        new BigDecimal("20.00"),
                        new NormalPricingStrategy()));
    }

    @Test
    void testPeakHourPricing() {
        assertEquals(
                new BigDecimal("24.00"),
                pricingService.calculateFoodPrice(
                        new BigDecimal("20.00"),
                        new PeakHourPricingStrategy()));
    }

    @Test
    void testExpressPricing() {
        assertEquals(
                new BigDecimal("26.00"),
                pricingService.calculateFoodPrice(
                        new BigDecimal("20.00"),
                        new ExpressPricingStrategy()));
    }

    @Test
    void testPromotionalPricing() {
        assertEquals(
                new BigDecimal("17.00"),
                pricingService.calculateFoodPrice(
                        new BigDecimal("20.00"),
                        new PromotionalPricingStrategy()));
    }

    @Test
    void testNullSubtotalRejected() {
        assertThrows(
                NullPointerException.class,
                () -> pricingService.calculateFoodPrice(
                        null,
                        new NormalPricingStrategy()));
    }

    @Test
    void testNullStrategyRejected() {
        assertThrows(
                NullPointerException.class,
                () -> pricingService.calculateFoodPrice(
                        new BigDecimal("20.00"),
                        null));
    }

    @Test
    void testNegativeSubtotalRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> pricingService.calculateFoodPrice(
                        new BigDecimal("-5.00"),
                        new NormalPricingStrategy()));
    }
}
