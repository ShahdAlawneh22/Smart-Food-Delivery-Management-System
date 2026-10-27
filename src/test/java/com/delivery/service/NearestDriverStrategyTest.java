package com.delivery.service;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.delivery.domain.Driver;
import com.delivery.domain.DriverStatus;

class NearestDriverStrategyTest {

    private final DriverSelectionStrategy strategy =
            new NearestDriverStrategy();

    @Test
    void testSelectNearestAvailableDriver() {

        Driver ahmad = new Driver(
                1, "Ahmad", DriverStatus.AVAILABLE, 2.5, 8);

        Driver omar = new Driver(
                2, "Omar", DriverStatus.AVAILABLE, 1.2, 12);

        Driver khaled = new Driver(
                3, "Khaled", DriverStatus.AVAILABLE, 4.0, 6);

        Optional<Driver> selected = strategy.selectDriver(
                List.of(ahmad, omar, khaled));

        assertTrue(selected.isPresent());
        assertEquals(2, selected.get().getId());
    }

    @Test
    void testBusyDriverIsIgnored() {

        Driver busy = new Driver(
                4, "Ali", DriverStatus.BUSY, 0.5, 3);

        Driver available = new Driver(
                2, "Omar", DriverStatus.AVAILABLE, 1.2, 12);

        Optional<Driver> selected = strategy.selectDriver(
                List.of(busy, available));

        assertTrue(selected.isPresent());
        assertEquals(2, selected.get().getId());
    }

    @Test
    void testNoAvailableDriverReturnsEmpty() {

        Driver busy = new Driver(
                4, "Ali", DriverStatus.BUSY, 0.5, 3);

        Optional<Driver> selected =
                strategy.selectDriver(List.of(busy));

        assertTrue(selected.isEmpty());
    }

    @Test
    void testEmptyListReturnsEmpty() {

        Optional<Driver> selected =
                strategy.selectDriver(List.of());

        assertTrue(selected.isEmpty());
    }

    @Test
    void testTieSelectsLowerDriverId() {

        Driver first = new Driver(
                5, "Ahmad", DriverStatus.AVAILABLE, 2.0, 8);

        Driver second = new Driver(
                2, "Omar", DriverStatus.AVAILABLE, 2.0, 10);

        Optional<Driver> selected = strategy.selectDriver(
                List.of(first, second));

        assertTrue(selected.isPresent());
        assertEquals(2, selected.get().getId());
    }
}