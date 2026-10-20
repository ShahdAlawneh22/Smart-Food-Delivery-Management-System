
package com.delivery.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL =
            "jdbc:postgresql://localhost:5432/smart_food_delivery";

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
