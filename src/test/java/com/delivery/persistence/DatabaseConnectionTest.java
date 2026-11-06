
package com.delivery.persistence;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;
import java.sql.SQLException;

import org.junit.jupiter.api.Test;

class DatabaseConnectionTest {

    @Test
    void testDatabaseConnection() throws SQLException {

        try (Connection connection = DatabaseConnection.getConnection()) {

            assertNotNull(connection);
            assertFalse(connection.isClosed());
            assertEquals(
                    System.getenv().getOrDefault("DB_NAME", "smart_food_delivery"),
                    connection.getCatalog()
            );
        }
    }
}
