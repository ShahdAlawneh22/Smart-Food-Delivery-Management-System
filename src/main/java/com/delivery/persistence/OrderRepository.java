
package com.delivery.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.delivery.domain.Order;
import com.delivery.domain.OrderItem;

public class OrderRepository {

    

    // US2.3 - Save order with delivery information
    public int saveOrder(
            Order order,
            String deliveryZone,
            String deliveryAddress) throws SQLException {

        if (order == null) {
            throw new IllegalArgumentException(
                    "Order cannot be null"
            );
        }

        if (deliveryZone == null
                || deliveryZone.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Delivery zone cannot be empty"
            );
        }

        if (deliveryAddress == null
                || deliveryAddress.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Delivery address cannot be empty"
            );
        }

        return insertOrder(
                order,
                deliveryZone.trim(),
                deliveryAddress.trim()
        );
    }

    private int insertOrder(
            Order order,
            String deliveryZone,
            String deliveryAddress) throws SQLException {

        if (order == null) {
            throw new IllegalArgumentException(
                    "Order cannot be null"
            );
        }

        String orderSql =
                "INSERT INTO orders "
                + "(customer_id, restaurant_id, status, "
                + "total_amount, delivery_zone, delivery_address) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        String itemSql =
                "INSERT INTO order_items "
                + "(order_id, menu_item_id, quantity, unit_price) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection connection =
                DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                int generatedOrderId;

                try (PreparedStatement orderStatement =
                        connection.prepareStatement(
                                orderSql,
                                Statement.RETURN_GENERATED_KEYS)) {

                    orderStatement.setInt(
                            1, order.getCustomerId()
                    );
                    orderStatement.setInt(
                            2, order.getRestaurantId()
                    );
                    orderStatement.setString(
                            3, order.getStatus().name()
                    );
                    orderStatement.setDouble(
                            4, order.getTotal()
                    );
                    orderStatement.setString(
                            5, deliveryZone
                    );
                    orderStatement.setString(
                            6, deliveryAddress
                    );

                    orderStatement.executeUpdate();

                    try (ResultSet keys =
                            orderStatement.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new SQLException(
                                    "Failed to generate order ID"
                            );
                        }

                        generatedOrderId = keys.getInt(1);
                    }
                }

                try (PreparedStatement itemStatement =
                        connection.prepareStatement(itemSql)) {

                    for (OrderItem item : order.getItems()) {

                        itemStatement.setInt(
                                1, generatedOrderId
                        );
                        itemStatement.setInt(
                                2, item.getMenuItem().getId()
                        );
                        itemStatement.setInt(
                                3, item.getQuantity()
                        );
                        itemStatement.setDouble(
                                4, item.getMenuItem().getPrice()
                        );

                        itemStatement.addBatch();
                    }

                    itemStatement.executeBatch();
                }

                connection.commit();
                return generatedOrderId;

            } catch (SQLException | RuntimeException e) {

                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                throw e;
            }
        }
    }

    

    // US2.4 - Cancel only the customer's own pending order
    public boolean cancelOrder(
            int orderId,
            int customerId) throws SQLException {

        if (orderId <= 0) {
            throw new IllegalArgumentException(
                    "Order ID must be positive"
            );
        }

        if (customerId <= 0) {
            throw new IllegalArgumentException(
                    "Customer ID must be positive"
            );
        }

        String sql =
                "UPDATE orders "
                + "SET status = 'CANCELLED' "
                + "WHERE id = ? "
                + "AND customer_id = ? "
                + "AND status = 'PENDING'";

        try (Connection connection =
                DatabaseConnection.getConnection();
             PreparedStatement statement =
                connection.prepareStatement(sql)) {

            statement.setInt(1, orderId);
            statement.setInt(2, customerId);

            return statement.executeUpdate() == 1;
        }
    }
 // US3.1 - Assign an available driver to an order
    public boolean assignDriver(int orderId, int driverId)
            throws SQLException {

        if (orderId <= 0 || driverId <= 0) {
            throw new IllegalArgumentException(
                    "Order ID and Driver ID must be positive");
        }

        String lockOrderSql =
                "SELECT id FROM orders "
                + "WHERE id = ? "
                + "AND driver_id IS NULL "
                + "AND status IN ('PENDING', 'PREPARING', 'READY') "
                + "FOR UPDATE";

        String updateDriverSql =
                "UPDATE drivers SET status = 'BUSY' "
                + "WHERE id = ? AND status = 'AVAILABLE'";

        String updateOrderSql =
                "UPDATE orders SET driver_id = ? "
                + "WHERE id = ? AND driver_id IS NULL";

        try (Connection connection =
                DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                // Lock and verify the order first
                try (PreparedStatement statement =
                        connection.prepareStatement(lockOrderSql)) {

                    statement.setInt(1, orderId);

                    try (ResultSet result = statement.executeQuery()) {
                        if (!result.next()) {
                            connection.rollback();
                            return false;
                        }
                    }
                }

                // Assign only an available driver
                try (PreparedStatement statement =
                        connection.prepareStatement(updateDriverSql)) {

                    statement.setInt(1, driverId);

                    if (statement.executeUpdate() != 1) {
                        connection.rollback();
                        return false;
                    }
                }

                // Record the driver in the order
                try (PreparedStatement statement =
                        connection.prepareStatement(updateOrderSql)) {

                    statement.setInt(1, driverId);
                    statement.setInt(2, orderId);

                    if (statement.executeUpdate() != 1) {
                        connection.rollback();
                        return false;
                    }
                }

                connection.commit();
                return true;

            } catch (SQLException | RuntimeException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                throw e;
            }
        }
    }
}
