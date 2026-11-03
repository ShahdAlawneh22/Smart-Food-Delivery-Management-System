
package com.delivery.persistence;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.delivery.domain.PaymentStatus;

/**
 * Manages cash payments in the PostgreSQL database.
 *
 * <p>Each order can have one payment record.
 * A cash payment starts as PENDING and becomes PAID
 * only after cash collection is confirmed.</p>
 */
public class PaymentRepository {

    /**
     * Creates a payment repository.
     */
    public PaymentRepository() {
    }

    /**
     * Registers a pending cash payment for an order.
     *
     * <p>The payment amount must match the order's final total.
     * Cancelled orders and orders with an existing payment
     * record are rejected.</p>
     *
     * @param orderId order identifier
     * @param amount expected cash payment amount
     * @return true if a pending payment is registered
     * @throws SQLException if database access fails
     * @throws IllegalArgumentException if input is invalid
     */
    public boolean registerCashPayment(
            int orderId,
            BigDecimal amount) throws SQLException {

        validatePaymentInput(orderId, amount);

        String orderSql =
                "SELECT total_amount, status FROM orders "
                + "WHERE id = ? FOR UPDATE";

        String existingSql =
                "SELECT id FROM payments WHERE order_id = ?";

        String insertSql =
                "INSERT INTO payments "
                + "(order_id, amount, payment_method, payment_status) "
                + "VALUES (?, ?, 'CASH', 'PENDING')";

        try (Connection connection =
                DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                try (PreparedStatement statement =
                        connection.prepareStatement(orderSql)) {

                    statement.setInt(1, orderId);

                    try (ResultSet result = statement.executeQuery()) {

                        if (!result.next()) {
                            connection.rollback();
                            return false;
                        }

                        BigDecimal orderTotal =
                                result.getBigDecimal("total_amount");

                        String orderStatus =
                                result.getString("status");

                        if ("CANCELLED".equals(orderStatus)
                                || orderTotal == null
                                || orderTotal.compareTo(amount) != 0) {

                            connection.rollback();
                            return false;
                        }
                    }
                }

                try (PreparedStatement statement =
                        connection.prepareStatement(existingSql)) {

                    statement.setInt(1, orderId);

                    try (ResultSet result = statement.executeQuery()) {

                        if (result.next()) {
                            connection.rollback();
                            return false;
                        }
                    }
                }

                try (PreparedStatement statement =
                        connection.prepareStatement(insertSql)) {

                    statement.setInt(1, orderId);
                    statement.setBigDecimal(2, amount);

                    if (statement.executeUpdate() != 1) {
                        connection.rollback();
                        return false;
                    }
                }

                connection.commit();
                return true;

            } catch (SQLException | RuntimeException e) {
                rollbackSafely(connection, e);
                throw e;
            }
        }
    }

    /**
     * Confirms that cash was received for an existing payment.
     *
     * <p>Only a pending payment can become PAID.
     * Repeated confirmation attempts are rejected.</p>
     *
     * @param orderId order identifier
     * @return true if cash collection is confirmed
     * @throws SQLException if database access fails
     * @throws IllegalArgumentException if orderId is invalid
     */
    public boolean confirmCashPayment(int orderId)
            throws SQLException {

        if (orderId <= 0) {
            throw new IllegalArgumentException(
                    "Order ID must be positive");
        }

        String sql =
                "UPDATE payments "
                + "SET payment_status = 'PAID', "
                + "paid_at = CURRENT_TIMESTAMP "
                + "WHERE order_id = ? "
                + "AND payment_method = 'CASH' "
                + "AND payment_status = 'PENDING' "
                + "AND EXISTS ("
                + "SELECT 1 FROM orders "
                + "WHERE orders.id = payments.order_id "
                + "AND orders.status <> 'CANCELLED')";

        try (Connection connection =
                     DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, orderId);

            return statement.executeUpdate() == 1;
        }
    }

    /**
     * Returns the payment status associated with an order.
     *
     * @param orderId order identifier
     * @return payment status, or null if no payment exists
     * @throws SQLException if database access fails
     */
    public PaymentStatus findPaymentStatus(int orderId)
            throws SQLException {

        if (orderId <= 0) {
            throw new IllegalArgumentException(
                    "Order ID must be positive");
        }

        String sql =
                "SELECT payment_status FROM payments "
                + "WHERE order_id = ?";

        try (Connection connection =
                     DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, orderId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return PaymentStatus.valueOf(
                            result.getString("payment_status"));
                }
            }
        }

        return null;
    }

    /**
     * Validates a cash payment request.
     *
     * @param orderId order identifier
     * @param amount payment amount
     * @throws IllegalArgumentException if input is invalid
     */
    private void validatePaymentInput(
            int orderId,
            BigDecimal amount) {

        if (orderId <= 0) {
            throw new IllegalArgumentException(
                    "Order ID must be positive");
        }

        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Payment amount must be positive");
        }

        if (amount.scale() > 2) {
            throw new IllegalArgumentException(
                    "Payment amount cannot have more than "
                    + "two decimal places");
        }
    }

    /**
     * Attempts to roll back a transaction after an error.
     *
     * @param connection active database connection
     * @param originalError exception that caused rollback
     */
    private void rollbackSafely(
            Connection connection,
            Exception originalError) {

        try {
            connection.rollback();
        } catch (SQLException rollbackError) {
            originalError.addSuppressed(rollbackError);
        }
    }
}
