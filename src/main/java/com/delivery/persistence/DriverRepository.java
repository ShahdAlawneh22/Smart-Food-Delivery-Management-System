package com.delivery.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.delivery.domain.Driver;
import com.delivery.domain.DriverStatus;

public class DriverRepository {

    public List<Driver> findAvailableDrivers()
            throws SQLException {

        List<Driver> drivers = new ArrayList<>();

        String sql = """
            SELECT id, name, status,
                   distance_km, estimated_arrival_minutes
            FROM drivers
            WHERE status = 'AVAILABLE'
            ORDER BY id
            """;

        try (Connection connection =
                     DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet resultSet =
                     statement.executeQuery()) {

            while (resultSet.next()) {

                Driver driver = new Driver(
                    resultSet.getInt("id"),
                    resultSet.getString("name"),
                    DriverStatus.valueOf(
                        resultSet.getString("status")
                    ),
                    resultSet.getDouble("distance_km"),
                    resultSet.getInt("estimated_arrival_minutes")
                );

                drivers.add(driver);
            }
        }

        return drivers;
    }
}