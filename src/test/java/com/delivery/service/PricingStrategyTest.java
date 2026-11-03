
package com.delivery.service;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

/**
 * Tests the dynamic pricing strategies used in Sprint 4.
 */
class PricingStrategyTest {

    @Test
    void testNormalPricing() {
        PricingStrategy strategy = new NormalPricingStrategy();

        assertEquals(
                new BigDecimal("20.00"),
                strategy.calculatePrice(new BigDecimal("20.00")));
    }

    @Test
    void testPeakHourPricing() {
        PricingStrategy strategy = new PeakHourPricingStrategy();

        assertEquals(
                new BigDecimal("24.00"),
                strategy.calculatePrice(new BigDecimal("20.00")));
    }

    @Test
    void testExpressPricing() {
        PricingStrategy strategy = new ExpressPricingStrategy();

        assertEquals(
                new BigDecimal("26.00"),
                strategy.calculatePrice(new BigDecimal("20.00")));
    }

    @Test
    void testPromotionalPricing() {
        PricingStrategy strategy = new PromotionalPricingStrategy();

        assertEquals(
                new BigDecimal("17.00"),
                strategy.calculatePrice(new BigDecimal("20.00")));
    }

    @Test
    void testPromotionalRounding() {
        PricingStrategy strategy = new PromotionalPricingStrategy();

        assertEquals(
                new BigDecimal("8.50"),
                strategy.calculatePrice(new BigDecimal("10.00")));
    }

    @Test
    void testNegativeAmountRejected() {
        PricingStrategy[] strategies = {
                new NormalPricingStrategy(),
                new PeakHourPricingStrategy(),
                new ExpressPricingStrategy(),
                new PromotionalPricingStrategy()
        };

        for (PricingStrategy strategy : strategies) {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> strategy.calculatePrice(
                            new BigDecimal("-1.00")));
        }
    }

    @Test
    void testNullAmountRejected() {
        PricingStrategy[] strategies = {
                new NormalPricingStrategy(),
                new PeakHourPricingStrategy(),
                new ExpressPricingStrategy(),
                new PromotionalPricingStrategy()
        };

        for (PricingStrategy strategy : strategies) {
            assertThrows(
                    NullPointerException.class,
                    () -> strategy.calculatePrice(null));
        }
    }
}
