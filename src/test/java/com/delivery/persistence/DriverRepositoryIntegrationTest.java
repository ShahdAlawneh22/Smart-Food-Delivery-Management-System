
package com.delivery.persistence;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.delivery.domain.Driver;
import com.delivery.domain.DriverStatus;

class DriverRepositoryIntegrationTest {

    @Test
    void testFindAvailableDrivers() throws SQLException {

        DriverRepository repository = new DriverRepository();

        // Read the currently available drivers directly
        // from the database as the expected result.
        Set<Integer> expectedDriverIds = new HashSet<>();

        String sql = """
                SELECT id
                FROM drivers
                WHERE status = 'AVAILABLE'
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                expectedDriverIds.add(resultSet.getInt("id"));
            }
        }

        // Execute the repository method under test.
        List<Driver> drivers = repository.findAvailableDrivers();

        assertNotNull(drivers);

        // Verify that no duplicate driver IDs are returned.
        Set<Integer> actualDriverIds = new HashSet<>();

        for (Driver driver : drivers) {
            assertNotNull(driver);

            assertTrue(driver.getId() > 0);

            assertEquals(
                    DriverStatus.AVAILABLE,
                    driver.getStatus()
            );

            assertTrue(
                    actualDriverIds.add(driver.getId()),
                    "Duplicate driver returned: " + driver.getId()
            );
        }

        // Verify that the repository returns exactly
        // the available drivers stored in PostgreSQL.
        assertEquals(
                expectedDriverIds,
                actualDriverIds,
                "Returned drivers must match the available drivers "
                + "in the database."
        );
    }
}
