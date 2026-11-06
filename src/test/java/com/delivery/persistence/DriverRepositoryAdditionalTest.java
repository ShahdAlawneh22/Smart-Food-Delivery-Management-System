
package com.delivery.persistence;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import com.delivery.domain.BicycleDriver;
import com.delivery.domain.CarDriver;
import com.delivery.domain.Driver;
import com.delivery.domain.DriverStatus;
import com.delivery.domain.ElectricVehicleDriver;
import com.delivery.domain.MotorcycleDriver;

class DriverRepositoryAdditionalTest {

    private final DriverRepository repository =
            new DriverRepository();

    @Test
    void testAllFiveDriverTypesAreLoaded()
            throws SQLException {

        Connection connection = mock(Connection.class);
        PreparedStatement statement =
                mock(PreparedStatement.class);
        ResultSet resultSet = mock(ResultSet.class);

        when(connection.prepareStatement(anyString()))
                .thenReturn(statement);

        when(statement.executeQuery())
                .thenReturn(resultSet);

        // Five drivers followed by the end of the result set.
        when(resultSet.next()).thenReturn(
                true, true, true, true, true, false
        );

        when(resultSet.getInt("id"))
                .thenReturn(1, 2, 3, 4, 5);

        when(resultSet.getString("name"))
                .thenReturn(
                        "Generic Driver",
                        "Bicycle Driver",
                        "Motorcycle Driver",
                        "Car Driver",
                        "Electric Driver"
                );

        when(resultSet.getString("status"))
                .thenReturn("AVAILABLE");

        when(resultSet.getDouble("distance_km"))
                .thenReturn(1.0);

        when(resultSet.getInt(
                "estimated_arrival_minutes"))
                .thenReturn(5);

        when(resultSet.getString("driver_type"))
                .thenReturn(
                        "GENERIC",
                        "BICYCLE",
                        "MOTORCYCLE",
                        "CAR",
                        "ELECTRIC_VEHICLE"
                );

        when(resultSet.getBigDecimal(
                "max_delivery_distance_km"))
                .thenReturn(new BigDecimal("5.00"));

        when(resultSet.getInt("max_order_items"))
                .thenReturn(10);

        when(resultSet.getBigDecimal(
                "battery_range_km"))
                .thenReturn(new BigDecimal("80.00"));

        try (MockedStatic<DatabaseConnection> database =
                mockStatic(DatabaseConnection.class)) {

            database.when(DatabaseConnection::getConnection)
                    .thenReturn(connection);

            List<Driver> drivers =
                    repository.findAvailableDrivers();

            assertEquals(5, drivers.size());

            assertEquals(
                    Driver.class,
                    drivers.get(0).getClass()
            );

            assertInstanceOf(
                    BicycleDriver.class,
                    drivers.get(1)
            );

            assertInstanceOf(
                    MotorcycleDriver.class,
                    drivers.get(2)
            );

            assertInstanceOf(
                    CarDriver.class,
                    drivers.get(3)
            );

            assertInstanceOf(
                    ElectricVehicleDriver.class,
                    drivers.get(4)
            );

            for (int i = 0; i < drivers.size(); i++) {

                assertEquals(
                        i + 1,
                        drivers.get(i).getId()
                );

                assertEquals(
                        DriverStatus.AVAILABLE,
                        drivers.get(i).getStatus()
                );
            }

            verify(statement).executeQuery();

            verify(resultSet).close();
            verify(statement).close();
            verify(connection).close();
        }
    }

    @Test
    void testEmptyDatabaseReturnsEmptyDriverList()
            throws SQLException {

        Connection connection = mock(Connection.class);
        PreparedStatement statement =
                mock(PreparedStatement.class);
        ResultSet resultSet = mock(ResultSet.class);

        when(connection.prepareStatement(anyString()))
                .thenReturn(statement);

        when(statement.executeQuery())
                .thenReturn(resultSet);

        when(resultSet.next()).thenReturn(false);

        try (MockedStatic<DatabaseConnection> database =
                mockStatic(DatabaseConnection.class)) {

            database.when(DatabaseConnection::getConnection)
                    .thenReturn(connection);

            List<Driver> drivers =
                    repository.findAvailableDrivers();

            assertNotNull(drivers);
            assertTrue(drivers.isEmpty());

            verify(resultSet).next();

            verify(resultSet).close();
            verify(statement).close();
            verify(connection).close();
        }
    }

    @Test
    void testDatabaseFailureIsPropagated()
            throws SQLException {

        Connection connection = mock(Connection.class);

        SQLException databaseError =
                new SQLException("Mock database failure");

        when(connection.prepareStatement(anyString()))
                .thenThrow(databaseError);

        try (MockedStatic<DatabaseConnection> database =
                mockStatic(DatabaseConnection.class)) {

            database.when(DatabaseConnection::getConnection)
                    .thenReturn(connection);

            SQLException exception = assertThrows(
                    SQLException.class,
                    () -> repository.findAvailableDrivers()
            );

            assertSame(
                    databaseError,
                    exception
            );

            verify(connection).close();
        }
    }
}
