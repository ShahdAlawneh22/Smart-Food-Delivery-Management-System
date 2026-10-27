package com.delivery.domain;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class DriverTest {

    @Test
    void testNewAvailableDriver() {
        Driver driver = new Driver(
                1, "Ahmad", DriverStatus.AVAILABLE, 2.5, 8);

        assertEquals(1, driver.getId());
        assertEquals("Ahmad", driver.getName());
        assertTrue(driver.isAvailable());
        assertEquals(DriverStatus.AVAILABLE, driver.getStatus());
    }

    @Test
    void testAvailableDriverBecomesBusy() {
        Driver driver = new Driver(
                1, "Ahmad", DriverStatus.AVAILABLE, 2.5, 8);

        driver.markBusy();

        assertEquals(DriverStatus.BUSY, driver.getStatus());
        assertFalse(driver.isAvailable());
    }

    @Test
    void testBusyDriverCannotBeAssignedAgain() {
        Driver driver = new Driver(
                1, "Ahmad", DriverStatus.BUSY, 2.5, 8);

        assertThrows(
                IllegalStateException.class,
                () -> driver.markBusy()
        );
    }

    @Test
    void testInvalidDriverIdIsRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Driver(
                        0, "Ahmad", DriverStatus.AVAILABLE, 2.5, 8)
        );
    }

    @Test
    void testInvalidDistanceIsRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Driver(
                        1, "Ahmad", DriverStatus.AVAILABLE, -1.0, 8)
        );
    }

    @Test
    void testInvalidArrivalTimeIsRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Driver(
                        1, "Ahmad", DriverStatus.AVAILABLE, 2.5, -5)
        );
    }
}