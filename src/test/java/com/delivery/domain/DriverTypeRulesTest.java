package com.delivery.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class DriverTypeRulesTest {

    @Test
    void bicycleAcceptsDistanceAtLimitAndRejectsLongerRoute() {
        BicycleDriver driver = new BicycleDriver(
                1, "Bike", DriverStatus.AVAILABLE, 1, 5,
                new BigDecimal("5.00"));

        assertTrue(driver.canServe(new DeliveryRequirements(
                new BigDecimal("5.00"), 1)));
        assertFalse(driver.canServe(new DeliveryRequirements(
                new BigDecimal("5.01"), 1)));
        assertEquals(DriverType.BICYCLE, driver.getType());
    }

    @Test
    void motorcycleUsesConfiguredMediumDistanceLimit() {
        MotorcycleDriver driver = new MotorcycleDriver(
                2, "Moto", DriverStatus.AVAILABLE, 2, 8,
                new BigDecimal("20.00"));

        assertTrue(driver.canServe(new DeliveryRequirements(
                new BigDecimal("15.00"), 2)));
        assertFalse(driver.canServe(new DeliveryRequirements(
                new BigDecimal("20.01"), 2)));
    }

    @Test
    void carAcceptsOrdersUpToItsItemCapacity() {
        CarDriver driver = new CarDriver(
                3, "Car", DriverStatus.AVAILABLE, 3, 10, 8);

        assertTrue(driver.canServe(new DeliveryRequirements(
                new BigDecimal("30.00"), 8)));
        assertFalse(driver.canServe(new DeliveryRequirements(
                new BigDecimal("30.00"), 9)));
    }

    @Test
    void electricVehicleRequiresEnoughBatteryRange() {
        ElectricVehicleDriver driver = new ElectricVehicleDriver(
                4, "EV", DriverStatus.AVAILABLE, 2, 7,
                new BigDecimal("12.00"));

        assertTrue(driver.canServe(new DeliveryRequirements(
                new BigDecimal("12.00"), 2)));
        assertFalse(driver.canServe(new DeliveryRequirements(
                new BigDecimal("12.01"), 2)));
    }

    @Test
    void invalidVehicleCapacitiesAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new BicycleDriver(1, "Bike", DriverStatus.AVAILABLE,
                        1, 5, BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class,
                () -> new CarDriver(2, "Car", DriverStatus.AVAILABLE,
                        1, 5, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new ElectricVehicleDriver(3, "EV",
                        DriverStatus.AVAILABLE, 1, 5,
                        new BigDecimal("-1.00")));
    }
}
