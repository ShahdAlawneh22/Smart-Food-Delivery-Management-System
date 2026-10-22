
package com.delivery.persistence;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.delivery.domain.MenuItem;
import com.delivery.domain.Order;
import com.delivery.domain.OrderItem;

class OrderRepositoryIntegrationTest {

    private final OrderRepository repository = new OrderRepository();

    private int findCustomerId() throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT id FROM users WHERE username = ?")) {

            ps.setString(1, "customer");

            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next(), "Test customer is missing");
                return rs.getInt(1);
            }
        }
    }

    private MenuItem findAvailableMenuItem() throws SQLException {
        String sql =
                "SELECT id, restaurant_id, name, price, is_available "
                + "FROM menu_items WHERE is_available = TRUE "
                + "ORDER BY id LIMIT 1";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            assertTrue(rs.next(), "No available menu item found");

            return new MenuItem(
                    rs.getInt("id"),
                    rs.getInt("restaurant_id"),
                    rs.getString("name"),
                    rs.getDouble("price"),
                    rs.getBoolean("is_available")
            );
        }
    }

    private int countOrderItems(int orderId) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT COUNT(*) FROM order_items WHERE order_id = ?")) {

            ps.setInt(1, orderId);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private long countOrders() throws SQLException {
        String sql = "SELECT COUNT(*) FROM orders";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            rs.next();
            return rs.getLong(1);
        }
    }

    private void deleteTestOrder(int orderId) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "DELETE FROM orders WHERE id = ?")) {

            ps.setInt(1, orderId);
            ps.executeUpdate();
        }
    }

    @Test
    void testSaveOrderAndItsItems() throws SQLException {

        MenuItem menuItem = findAvailableMenuItem();
        OrderItem orderItem = new OrderItem(menuItem, 2);

        Order order = new Order(
                1,
                findCustomerId(),
                menuItem.getRestaurantId(),
                List.of(orderItem)
        );

        int savedOrderId = 0;

        try {
            savedOrderId = repository.saveOrder(order);

            assertTrue(savedOrderId > 0);
            assertEquals(1, countOrderItems(savedOrderId));

        } finally {
            if (savedOrderId > 0) {
                deleteTestOrder(savedOrderId);
            }
        }
    }

    @Test
    void testNullOrderIsRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> repository.saveOrder(null)
        );
    }

    @Test
    void testRollbackWhenSavingOrderItemFails()
            throws SQLException {

        int customerId = findCustomerId();
        MenuItem existingItem = findAvailableMenuItem();

        // Find a menu item ID that does not exist in the database.
        int invalidMenuItemId;

        String invalidIdSql =
                "SELECT COALESCE(MAX(id), 0) + 1 FROM menu_items";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps =
                     con.prepareStatement(invalidIdSql);
             ResultSet rs = ps.executeQuery()) {

            rs.next();
            invalidMenuItemId = rs.getInt(1);
        }

        MenuItem invalidItem = new MenuItem(
                invalidMenuItemId,
                existingItem.getRestaurantId(),
                "Invalid Test Item",
                5.00,
                true
        );

        OrderItem orderItem = new OrderItem(invalidItem, 1);

        Order order = new Order(
                1,
                customerId,
                existingItem.getRestaurantId(),
                List.of(orderItem)
        );

        long ordersBefore = countOrders();

        assertThrows(
                SQLException.class,
                () -> repository.saveOrder(order)
        );

        long ordersAfter = countOrders();

        assertEquals(
                ordersBefore,
                ordersAfter,
                "Order must not remain saved after a failed item insert"
        );
    }
}
