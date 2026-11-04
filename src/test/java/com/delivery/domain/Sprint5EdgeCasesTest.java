package com.delivery.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Boundary and compatibility tests for Sprint 5 domain rules. */
class Sprint5EdgeCasesTest {
    private DeliveryRequirements request(String distance, int count) {
        return new DeliveryRequirements(new BigDecimal(distance), count);
    }

    @Test void requirementsRejectNullAndNegativeButAllowZero() {
        assertThrows(NullPointerException.class, () -> new DeliveryRequirements(null, 0));
        assertThrows(IllegalArgumentException.class, () -> request("-0.01", 0));
        assertThrows(IllegalArgumentException.class, () -> request("0.00", -1));
        assertEquals(0, request("0.00", 0).getDeliveryDistanceKm().compareTo(BigDecimal.ZERO));
    }

    @Test void legacyDriverRemainsGenericAndCompatible() {
        Driver driver = new Driver(1, "Legacy", DriverStatus.AVAILABLE, 0.0, 0);
        assertEquals(DriverType.GENERIC, driver.getType());
        assertTrue(driver.canServe(request("250.00", 100)));
        assertThrows(NullPointerException.class, () -> driver.canServe(null));
    }

    @Test void bicycleExposesCapacityAndRejectsNullInputs() {
        BicycleDriver driver = new BicycleDriver(2, "Bike", DriverStatus.AVAILABLE,
                1.0, 5, new BigDecimal("6.00"));
        assertEquals(DriverType.BICYCLE, driver.getType());
        assertEquals(new BigDecimal("6.00"), driver.getMaximumDeliveryDistanceKm());
        assertThrows(NullPointerException.class, () -> driver.canServe(null));
        assertThrows(NullPointerException.class, () -> new BicycleDriver(3, "Bike",
                DriverStatus.AVAILABLE, 1.0, 5, null));
    }

    @Test void motorcycleExposesCapacityAndRejectsNullInputs() {
        MotorcycleDriver driver = new MotorcycleDriver(4, "Moto", DriverStatus.AVAILABLE,
                1.0, 5, new BigDecimal("18.00"));
        assertEquals(DriverType.MOTORCYCLE, driver.getType());
        assertEquals(new BigDecimal("18.00"), driver.getMaximumDeliveryDistanceKm());
        assertThrows(NullPointerException.class, () -> driver.canServe(null));
        assertThrows(NullPointerException.class, () -> new MotorcycleDriver(5, "Moto",
                DriverStatus.AVAILABLE, 1.0, 5, null));
    }

    @Test void carExposesCapacityAndRejectsNullRequirements() {
        CarDriver driver = new CarDriver(6, "Car", DriverStatus.AVAILABLE, 1.0, 5, 12);
        assertEquals(DriverType.CAR, driver.getType());
        assertEquals(12, driver.getMaximumOrderItems());
        assertThrows(NullPointerException.class, () -> driver.canServe(null));
    }

    @Test void electricVehicleExposesRangeAndRejectsNullInputs() {
        ElectricVehicleDriver driver = new ElectricVehicleDriver(7, "EV",
                DriverStatus.AVAILABLE, 1.0, 5, new BigDecimal("32.00"));
        assertEquals(DriverType.ELECTRIC_VEHICLE, driver.getType());
        assertEquals(new BigDecimal("32.00"), driver.getBatteryRangeKm());
        assertThrows(NullPointerException.class, () -> driver.canServe(null));
        assertThrows(NullPointerException.class, () -> new ElectricVehicleDriver(8, "EV",
                DriverStatus.AVAILABLE, 1.0, 5, null));
    }

    @Test void scheduledOrderRejectsNullClock() {
        MenuItem soup = new MenuItem(1, 1, "Soup", 4.00, true);
        List<OrderItem> items = List.of(new OrderItem(soup, 1));
        Clock clock = Clock.fixed(Instant.parse("2026-11-04T12:00:00Z"), ZoneOffset.UTC);
        LocalDateTime future = LocalDateTime.now(clock).plusHours(1);
        assertThrows(NullPointerException.class,
                () -> new ScheduledOrder(1, 1, items, future, null));
    }
}
