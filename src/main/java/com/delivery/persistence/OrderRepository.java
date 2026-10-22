
package com.delivery.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.delivery.domain.Order;
import com.delivery.domain.OrderItem;

public class OrderRepository {

    public int saveOrder(Order order) throws SQLException {

        if (order == null) {
            throw new IllegalArgumentException("Order cannot be null");
        }

        String orderSql =
                "INSERT INTO orders "
                + "(customer_id, restaurant_id, status, total_amount) "
                + "VALUES (?, ?, ?, ?)";

        String itemSql =
                "INSERT INTO order_items "
                + "(order_id, menu_item_id, quantity, unit_price) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                int generatedOrderId;

                try (PreparedStatement orderStatement =
                        connection.prepareStatement(
                                orderSql,
                                Statement.RETURN_GENERATED_KEYS)) {

                    orderStatement.setInt(1, order.getCustomerId());
                    orderStatement.setInt(2, order.getRestaurantId());
                    orderStatement.setString(3, order.getStatus().name());
                    orderStatement.setDouble(4, order.getTotal());

                    orderStatement.executeUpdate();

                    try (ResultSet keys = orderStatement.getGeneratedKeys()) {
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

                        itemStatement.setInt(1, generatedOrderId);
                        itemStatement.setInt(2, item.getMenuItem().getId());
                        itemStatement.setInt(3, item.getQuantity());
                        itemStatement.setDouble(
                                4, item.getMenuItem().getPrice());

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
}
