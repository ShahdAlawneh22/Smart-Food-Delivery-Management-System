package com.delivery.service;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

import com.delivery.domain.BicycleDriver;
import com.delivery.domain.DeliveryRequirements;
import com.delivery.domain.Driver;
import com.delivery.domain.DriverStatus;
import com.delivery.domain.MotorcycleDriver;

class DriverEligibilityStrategyTest {

    @Test
    void nearestStrategyChoosesNearestEligibleVehicle() {
        Driver bicycle = new BicycleDriver(
                1, "Nearest but limited", DriverStatus.AVAILABLE,
                0.2, 2, new BigDecimal("4.00"));
        Driver motorcycle = new MotorcycleDriver(
                2, "Eligible motorcycle", DriverStatus.AVAILABLE,
                2.0, 8, new BigDecimal("20.00"));
        DeliveryRequirements request = new DeliveryRequirements(
                new BigDecimal("8.00"), 3);

        assertEquals(2, new NearestDriverStrategy()
                .selectDriver(List.of(bicycle, motorcycle), request)
                .orElseThrow()
                .getId());
    }

    @Test
    void strategyReturnsEmptyWhenNoVehicleCanServeOrder() {
        Driver bicycle = new BicycleDriver(
                1, "Limited", DriverStatus.AVAILABLE,
                1.0, 5, new BigDecimal("3.00"));
        DeliveryRequirements request = new DeliveryRequirements(
                new BigDecimal("10.00"), 1);

        assertTrue(new FastestDriverStrategy()
                .selectDriver(List.of(bicycle), request)
                .isEmpty());
    }
}
