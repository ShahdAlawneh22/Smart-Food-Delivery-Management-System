package com.delivery.persistence;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.SQLException;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.delivery.domain.Driver;
import com.delivery.domain.DriverStatus;

class DriverRepositoryIntegrationTest {

    @Test
    void testFindAvailableDrivers() throws SQLException {

        DriverRepository repository = new DriverRepository();

        List<Driver> drivers = repository.findAvailableDrivers();

        // The test data currently contains three available drivers.
        assertEquals(3, drivers.size());

        // Every returned driver must be available.
        assertTrue(drivers.stream().allMatch(
                driver -> driver.getStatus() == DriverStatus.AVAILABLE
        ));

        // The busy driver (Ali, ID = 4) must not be returned.
        assertFalse(drivers.stream().anyMatch(
                driver -> driver.getId() == 4
        ));

        // Verify that the expected drivers are returned.
        assertTrue(drivers.stream().anyMatch(
                driver -> driver.getName().equals("Ahmad")
        ));

        assertTrue(drivers.stream().anyMatch(
                driver -> driver.getName().equals("Omar")
        ));

        assertTrue(drivers.stream().anyMatch(
                driver -> driver.getName().equals("Khaled")
        ));
    }
}