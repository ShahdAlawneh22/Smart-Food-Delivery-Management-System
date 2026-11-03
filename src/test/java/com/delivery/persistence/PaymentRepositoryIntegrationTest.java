
package com.delivery.persistence;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.delivery.domain.PaymentStatus;

/**
 * Integration tests for cash payments using PostgreSQL.
 *
 * <p>Each test uses a temporary order and removes its
 * payment and order records during cleanup.</p>
 */
class PaymentRepositoryIntegrationTest {

    private PaymentRepository paymentRepository;
    private int testOrderId;

    private static final BigDecimal ORDER_TOTAL =
            new BigDecimal("21.30");

    /**
     * Creates a temporary order for each integration test.
     *
     * @throws SQLException if database access fails
     */
    @BeforeEach
    void setUp() throws SQLException {

        paymentRepository = new PaymentRepository();

        try (Connection connection =
                DatabaseConnection.getConnection()) {

            int customerId;
            int restaurantId;

            try (PreparedStatement statement =
                    connection.prepareStatement(
                            "SELECT id FROM users LIMIT 1");
                 ResultSet result = statement.executeQuery()) {

                if (!result.next()) {
                    throw new SQLException(
                            "No test user is available");
                }

                customerId = result.getInt("id");
            }

            try (PreparedStatement statement =
                    connection.prepareStatement(
                            "SELECT id FROM restaurants LIMIT 1");
                 ResultSet result = statement.executeQuery()) {

                if (!result.next()) {
                    throw new SQLException(
                            "No test restaurant is available");
                }

                restaurantId = result.getInt("id");
            }

            String sql =
                    "INSERT INTO orders "
                    + "(customer_id, restaurant_id, status, "
                    + "total_amount, delivery_zone, delivery_address) "
                    + "VALUES (?, ?, 'PENDING', ?, ?, ?)";

            try (PreparedStatement statement =
                    connection.prepareStatement(
                            sql,
                            Statement.RETURN_GENERATED_KEYS)) {

                statement.setInt(1, customerId);
                statement.setInt(2, restaurantId);
                statement.setBigDecimal(3, ORDER_TOTAL);
                statement.setString(4, "Nablus");
                statement.setString(
                        5, "Test Street, Building 1");

                statement.executeUpdate();

                try (ResultSet keys =
                        statement.getGeneratedKeys()) {

                    assertTrue(keys.next());
                    testOrderId = keys.getInt(1);
                }
            }
        }
    }

    /**
     * Removes records created by the integration test.
     *
     * @throws SQLException if cleanup fails
     */
    @AfterEach
    void tearDown() throws SQLException {

        if (testOrderId <= 0) {
            return;
        }

        try (Connection connection =
                DatabaseConnection.getConnection()) {

            try (PreparedStatement statement =
                    connection.prepareStatement(
                            "DELETE FROM payments WHERE order_id = ?")) {

                statement.setInt(1, testOrderId);
                statement.executeUpdate();
            }

            try (PreparedStatement statement =
                    connection.prepareStatement(
                            "DELETE FROM orders WHERE id = ?")) {

                statement.setInt(1, testOrderId);
                statement.executeUpdate();
            }
        }
    }

    @Test
    void validCashPaymentIsRegistered()
            throws SQLException {

        assertTrue(
                paymentRepository.registerCashPayment(
                        testOrderId, ORDER_TOTAL));

        assertEquals(
                PaymentStatus.PENDING,
                paymentRepository.findPaymentStatus(
                        testOrderId));
    }

    @Test
    void wrongPaymentAmountIsRejected()
            throws SQLException {

        assertFalse(
                paymentRepository.registerCashPayment(
                        testOrderId,
                        new BigDecimal("10.00")));

        assertNull(
                paymentRepository.findPaymentStatus(
                        testOrderId));
    }

    @Test
    void duplicateCashPaymentIsRejected()
            throws SQLException {

        assertTrue(
                paymentRepository.registerCashPayment(
                        testOrderId, ORDER_TOTAL));

        assertFalse(
                paymentRepository.registerCashPayment(
                        testOrderId, ORDER_TOTAL));
    }

    @Test
    void cashPaymentCanBeConfirmed()
            throws SQLException {

        assertTrue(
                paymentRepository.registerCashPayment(
                        testOrderId, ORDER_TOTAL));

        assertTrue(
                paymentRepository.confirmCashPayment(
                        testOrderId));

        assertEquals(
                PaymentStatus.PAID,
                paymentRepository.findPaymentStatus(
                        testOrderId));
    }

    @Test
    void repeatedConfirmationIsRejected()
            throws SQLException {

        paymentRepository.registerCashPayment(
                testOrderId, ORDER_TOTAL);

        assertTrue(
                paymentRepository.confirmCashPayment(
                        testOrderId));

        assertFalse(
                paymentRepository.confirmCashPayment(
                        testOrderId));
    }

    @Test
    void missingOrderIsRejected()
            throws SQLException {

        assertFalse(
                paymentRepository.registerCashPayment(
                        Integer.MAX_VALUE,
                        ORDER_TOTAL));
    }

    @Test
    void negativeAmountIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> paymentRepository.registerCashPayment(
                        testOrderId,
                        new BigDecimal("-1.00")));
    }

    @Test
    void invalidOrderIdIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> paymentRepository.registerCashPayment(
                        0, ORDER_TOTAL));
    }

    @Test
    void paymentWithMoreThanTwoDecimalsIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> paymentRepository.registerCashPayment(
                        testOrderId,
                        new BigDecimal("21.301")));
    }

    @Test
    void cancelledOrderCannotBePaid()
            throws SQLException {

        try (Connection connection =
                DatabaseConnection.getConnection();
             PreparedStatement statement =
                connection.prepareStatement(
                        "UPDATE orders SET status = 'CANCELLED' "
                        + "WHERE id = ?")) {

            statement.setInt(1, testOrderId);
            statement.executeUpdate();
        }

        assertFalse(
                paymentRepository.registerCashPayment(
                        testOrderId, ORDER_TOTAL));
    }
}
