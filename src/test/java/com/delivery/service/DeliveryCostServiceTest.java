
package com.delivery.service;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class DeliveryCostServiceTest {

    @Test
    void testDeliveryFeeForFourKilometers() {
        DeliveryCostService service =
                new DeliveryCostService();

        BigDecimal fee = service.calculateDeliveryFee(
                new BigDecimal("4.00"));

        assertEquals(
                new BigDecimal("6.00"), fee);
    }

    @Test
    void testZeroDistanceHasZeroFee() {
        DeliveryCostService service =
                new DeliveryCostService();

        BigDecimal fee = service.calculateDeliveryFee(
                BigDecimal.ZERO);

        assertEquals(
                new BigDecimal("0.00"), fee);
    }

    @Test
    void testNegativeDistanceIsRejected() {
        DeliveryCostService service =
                new DeliveryCostService();

        assertThrows(
                IllegalArgumentException.class,
                () -> service.calculateDeliveryFee(
                        new BigDecimal("-2.00")));
    }

    @Test
    void testNullDistanceIsRejected() {
        DeliveryCostService service =
                new DeliveryCostService();

        assertThrows(
                IllegalArgumentException.class,
                () -> service.calculateDeliveryFee(null));
    }

    @Test
    void testCustomRatePerKilometer() {
        DeliveryCostService service =
                new DeliveryCostService(
                        new BigDecimal("2.00"));

        BigDecimal fee = service.calculateDeliveryFee(
                new BigDecimal("3.00"));

        assertEquals(
                new BigDecimal("6.00"), fee);
    }

    @Test
    void testNegativeRateIsRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new DeliveryCostService(
                        new BigDecimal("-1.00")));
    }

    @Test
    void testDecimalDistanceIsRoundedCorrectly() {
        DeliveryCostService service =
                new DeliveryCostService();

        BigDecimal fee = service.calculateDeliveryFee(
                new BigDecimal("2.25"));

        assertEquals(
                new BigDecimal("3.38"), fee);
    }
}
