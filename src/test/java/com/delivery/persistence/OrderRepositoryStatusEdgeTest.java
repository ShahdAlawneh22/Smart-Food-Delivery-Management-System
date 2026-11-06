
package com.delivery.persistence;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import com.delivery.domain.OrderStatus;

class OrderRepositoryStatusEdgeTest {

    private final OrderRepository repository =
            new OrderRepository();

    private static class DbMocks {
        Connection connection = mock(Connection.class);
        PreparedStatement select = mock(PreparedStatement.class);
        PreparedStatement updateOrder = mock(PreparedStatement.class);
        PreparedStatement releaseDriver = mock(PreparedStatement.class);
        ResultSet result = mock(ResultSet.class);

        void prepare(String currentStatus, Integer driverId)
                throws SQLException {

            when(connection.prepareStatement(anyString()))
                    .thenAnswer(invocation -> {

                        String sql = invocation.getArgument(0);

                        if (sql.startsWith("SELECT status")) {
                            return select;
                        }

                        if (sql.startsWith("UPDATE orders")) {
                            return updateOrder;
                        }

                        if (sql.startsWith("UPDATE drivers")) {
                            return releaseDriver;
                        }

                        throw new SQLException(
                                "Unexpected SQL: " + sql);
                    });

            when(select.executeQuery()).thenReturn(result);
            when(result.next()).thenReturn(true);
            when(result.getString("status"))
                    .thenReturn(currentStatus);
            when(result.getObject("driver_id"))
                    .thenReturn(driverId);

            when(updateOrder.executeUpdate()).thenReturn(1);
            when(releaseDriver.executeUpdate()).thenReturn(1);
        }
    }

    @Test
    void testInvalidOrderIdRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> repository.updateOrderStatus(
                        0, 2, OrderStatus.READY)
        );
    }

    @Test
    void testInvalidCustomerIdRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> repository.updateOrderStatus(
                        10, -2, OrderStatus.READY)
        );
    }

    @Test
    void testNullStatusRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> repository.updateOrderStatus(
                        10, 2, null)
        );
    }

    @Test
    void testMissingOrderReturnsFalse()
            throws SQLException {

        DbMocks db = new DbMocks();
        db.prepare("PENDING", null);

        when(db.result.next()).thenReturn(false);

        try (MockedStatic<DatabaseConnection> mocked =
                     mockStatic(DatabaseConnection.class)) {

            mocked.when(DatabaseConnection::getConnection)
                    .thenReturn(db.connection);

            boolean updated = repository.updateOrderStatus(
                    10, 2, OrderStatus.CONFIRMED);

            assertFalse(updated);
            verify(db.connection).rollback();
            verify(db.connection, never()).commit();
        }
    }

    @Test
    void testCancelledOrderCannotBeUpdated()
            throws SQLException {

        DbMocks db = new DbMocks();
        db.prepare("CANCELLED", null);

        try (MockedStatic<DatabaseConnection> mocked =
                     mockStatic(DatabaseConnection.class)) {

            mocked.when(DatabaseConnection::getConnection)
                    .thenReturn(db.connection);

            assertFalse(repository.updateOrderStatus(
                    10, 2, OrderStatus.CONFIRMED));

            verify(db.connection).rollback();
            verify(db.updateOrder, never()).executeUpdate();
        }
    }

    @Test
    void testReadyOrderWithoutDriverCannotGoOut()
            throws SQLException {

        DbMocks db = new DbMocks();
        db.prepare("READY", null);

        try (MockedStatic<DatabaseConnection> mocked =
                     mockStatic(DatabaseConnection.class)) {

            mocked.when(DatabaseConnection::getConnection)
                    .thenReturn(db.connection);

            assertFalse(repository.updateOrderStatus(
                    10, 2, OrderStatus.OUT_FOR_DELIVERY));

            verify(db.connection).rollback();
            verify(db.connection, never()).commit();
        }
    }

    @Test
    void testOrderUpdateAffectingNoRowsRollsBack()
            throws SQLException {

        DbMocks db = new DbMocks();
        db.prepare("PENDING", null);

        when(db.updateOrder.executeUpdate()).thenReturn(0);

        try (MockedStatic<DatabaseConnection> mocked =
                     mockStatic(DatabaseConnection.class)) {

            mocked.when(DatabaseConnection::getConnection)
                    .thenReturn(db.connection);

            assertFalse(repository.updateOrderStatus(
                    10, 2, OrderStatus.CONFIRMED));

            verify(db.connection).rollback();
            verify(db.connection, never()).commit();
        }
    }

    @Test
    void testDriverReleaseFailureRollsBack()
            throws SQLException {

        DbMocks db = new DbMocks();
        db.prepare("OUT_FOR_DELIVERY", 7);

        when(db.releaseDriver.executeUpdate()).thenReturn(0);

        try (MockedStatic<DatabaseConnection> mocked =
                     mockStatic(DatabaseConnection.class)) {

            mocked.when(DatabaseConnection::getConnection)
                    .thenReturn(db.connection);

            assertFalse(repository.updateOrderStatus(
                    10, 2, OrderStatus.DELIVERED));

            verify(db.releaseDriver).setInt(1, 7);
            verify(db.connection).rollback();
            verify(db.connection, never()).commit();
        }
    }

    @Test
    void testDeliveredOrderReleasesDriverAndCommits()
            throws SQLException {

        DbMocks db = new DbMocks();
        db.prepare("OUT_FOR_DELIVERY", 7);

        try (MockedStatic<DatabaseConnection> mocked =
                     mockStatic(DatabaseConnection.class)) {

            mocked.when(DatabaseConnection::getConnection)
                    .thenReturn(db.connection);

            assertTrue(repository.updateOrderStatus(
                    10, 2, OrderStatus.DELIVERED));

            verify(db.releaseDriver).setInt(1, 7);
            verify(db.releaseDriver).executeUpdate();
            verify(db.connection).commit();
            verify(db.connection, never()).rollback();
        }
    }

    @Test
    void testSqlFailureTriggersRollback()
            throws SQLException {

        DbMocks db = new DbMocks();
        db.prepare("PENDING", null);

        SQLException failure =
                new SQLException("Mock update failed");

        when(db.updateOrder.executeUpdate())
                .thenThrow(failure);

        try (MockedStatic<DatabaseConnection> mocked =
                     mockStatic(DatabaseConnection.class)) {

            mocked.when(DatabaseConnection::getConnection)
                    .thenReturn(db.connection);

            SQLException actual = assertThrows(
                    SQLException.class,
                    () -> repository.updateOrderStatus(
                            10, 2, OrderStatus.CONFIRMED)
            );

            assertSame(failure, actual);
            verify(db.connection).rollback();
            verify(db.connection, never()).commit();
        }
    }

    @Test
    void testRollbackFailureIsSuppressed()
            throws SQLException {

        DbMocks db = new DbMocks();
        db.prepare("PENDING", null);

        SQLException updateError =
                new SQLException("Mock update failed");

        SQLException rollbackError =
                new SQLException("Mock rollback failed");

        when(db.updateOrder.executeUpdate())
                .thenThrow(updateError);

        doThrow(rollbackError)
                .when(db.connection).rollback();

        try (MockedStatic<DatabaseConnection> mocked =
                     mockStatic(DatabaseConnection.class)) {

            mocked.when(DatabaseConnection::getConnection)
                    .thenReturn(db.connection);

            SQLException actual = assertThrows(
                    SQLException.class,
                    () -> repository.updateOrderStatus(
                            10, 2, OrderStatus.CONFIRMED)
            );

            assertSame(updateError, actual);

            assertEquals(1, actual.getSuppressed().length);
            assertSame(
                    rollbackError,
                    actual.getSuppressed()[0]
            );
        }
    }
}
