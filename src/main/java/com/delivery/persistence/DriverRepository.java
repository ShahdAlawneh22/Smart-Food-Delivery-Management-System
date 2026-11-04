package com.delivery.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.delivery.domain.Driver;
import com.delivery.domain.DriverStatus;
import com.delivery.domain.DriverType;
import com.delivery.domain.BicycleDriver;
import com.delivery.domain.MotorcycleDriver;
import com.delivery.domain.CarDriver;
import com.delivery.domain.ElectricVehicleDriver;

/**
 * Provides the driver repository component of the Smart Food Delivery Management System.
    
 */
public class DriverRepository {

    /**
     * Creates a DriverRepository instance.
     
     */
    public DriverRepository() {
    }


    /**
     * Finds available drivers.
     *
     * @return the result of this operation
     * @throws SQLException if a database operation fails
     */
    public List<Driver> findAvailableDrivers()
            throws SQLException {

        List<Driver> drivers = new ArrayList<>();

        String sql = """
            SELECT id, name, status, distance_km,
                   estimated_arrival_minutes, driver_type,
                   max_delivery_distance_km, max_order_items,
                   battery_range_km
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

                int id = resultSet.getInt("id");
                String name = resultSet.getString("name");
                DriverStatus status = DriverStatus.valueOf(
                        resultSet.getString("status"));
                double distanceKm = resultSet.getDouble("distance_km");
                int arrivalMinutes = resultSet.getInt(
                        "estimated_arrival_minutes");
                DriverType type = DriverType.valueOf(
                        resultSet.getString("driver_type"));

                Driver driver = switch (type) {
                    case GENERIC -> new Driver(
                            id, name, status, distanceKm, arrivalMinutes);
                    case BICYCLE -> new BicycleDriver(
                            id, name, status, distanceKm, arrivalMinutes,
                            resultSet.getBigDecimal(
                                    "max_delivery_distance_km"));
                    case MOTORCYCLE -> new MotorcycleDriver(
                            id, name, status, distanceKm, arrivalMinutes,
                            resultSet.getBigDecimal(
                                    "max_delivery_distance_km"));
                    case CAR -> new CarDriver(
                            id, name, status, distanceKm, arrivalMinutes,
                            resultSet.getInt("max_order_items"));
                    case ELECTRIC_VEHICLE -> new ElectricVehicleDriver(
                            id, name, status, distanceKm, arrivalMinutes,
                            resultSet.getBigDecimal("battery_range_km"));
                };

                drivers.add(driver);
            }
        }

        return drivers;
    }
}