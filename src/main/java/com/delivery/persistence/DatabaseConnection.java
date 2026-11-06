
package com.delivery.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Provides the database connection component of the Smart Food Delivery Management System.
     
 */
public class DatabaseConnection {

    /**
     * Creates a DatabaseConnection instance.
     
     */
    public DatabaseConnection() {
    }


    private static final String URL =
            "jdbc:postgresql://localhost:5432/"
            + System.getenv().getOrDefault(
                    "DB_NAME", "smart_food_delivery");
    /**
     * Returns the connection.
     *
     * @return the result of this operation
     * @throws SQLException if a database operation fails
    
     */
    public static Connection getConnection() throws SQLException {

        String username = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");

        if (username == null || password == null) {
            throw new SQLException(
                    "Database environment variables are missing."
            );
        }

        return DriverManager.getConnection(URL, username, password);
    }
}
