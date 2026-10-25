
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

    private final OrderRepository repository =
            new OrderRepository();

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

    private Order createValidOrder() throws SQLException {
        MenuItem menuItem = findAvailableMenuItem();
        OrderItem item = new OrderItem(menuItem, 2);

        return new Order(
                1,
                findCustomerId(),
                menuItem.getRestaurantId(),
                List.of(item)
        );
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

    private String findOrderStatus(int orderId) throws SQLException {
        String sql = "SELECT status FROM orders WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, orderId);

            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next(), "Test order was not found");
                return rs.getString("status");
            }
        }
    }

    private void updateOrderStatus(int orderId, String status)
            throws SQLException {

        String sql = "UPDATE orders SET status = ? WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, orderId);
            assertEquals(1, ps.executeUpdate());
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

    // Existing integration tests

    @Test
    void testSaveOrderAndItsItems() throws SQLException {
        Order order = createValidOrder();
        int savedOrderId = 0;

        try {
            savedOrderId = repository.saveOrder(order);

            assertTrue(savedOrderId > 0);
            assertEquals(1, countOrderItems(savedOrderId));
            assertEquals("PENDING", findOrderStatus(savedOrderId));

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

    @Test
    void testCancelPendingOrder() throws SQLException {
        int orderId = 0;

        try {
            orderId = repository.saveOrder(createValidOrder());

            assertEquals("PENDING", findOrderStatus(orderId));

            boolean cancelled = repository.cancelOrder(orderId);

            assertTrue(cancelled);
            assertEquals("CANCELLED", findOrderStatus(orderId));

        } finally {
            if (orderId > 0) {
                deleteTestOrder(orderId);
            }
        }
    }

    @Test
    void testCannotCancelAlreadyCancelledOrder()
            throws SQLException {

        int orderId = 0;

        try {
            orderId = repository.saveOrder(createValidOrder());

            assertTrue(repository.cancelOrder(orderId));
            assertFalse(repository.cancelOrder(orderId));

            assertEquals("CANCELLED", findOrderStatus(orderId));

        } finally {
            if (orderId > 0) {
                deleteTestOrder(orderId);
            }
        }
    }

    @Test
    void testCannotCancelPreparingOrder() throws SQLException {
        int orderId = 0;

        try {
            orderId = repository.saveOrder(createValidOrder());

            updateOrderStatus(orderId, "PREPARING");

            assertFalse(repository.cancelOrder(orderId));
            assertEquals("PREPARING", findOrderStatus(orderId));

        } finally {
            if (orderId > 0) {
                deleteTestOrder(orderId);
            }
        }
    }

    @Test
    void testCannotCancelNonExistingOrder()
            throws SQLException {

        assertFalse(
                repository.cancelOrder(Integer.MAX_VALUE)
        );
    }

    // New tests: customer-specific cancellation

    @Test
    void testCustomerCanCancelOwnPendingOrder()
            throws SQLException {

        int orderId = 0;

        try {
            Order order = createValidOrder();
            int customerId = order.getCustomerId();

            orderId = repository.saveOrder(order);

            assertTrue(
                    repository.cancelOrder(orderId, customerId)
            );

            assertEquals(
                    "CANCELLED",
                    findOrderStatus(orderId)
            );

        } finally {
            if (orderId > 0) {
                deleteTestOrder(orderId);
            }
        }
    }

    @Test
    void testAnotherCustomerCannotCancelOrder()
            throws SQLException {

        int orderId = 0;

        try {
            Order order = createValidOrder();
            int ownerId = order.getCustomerId();

            orderId = repository.saveOrder(order);

            // Use a different positive customer ID.
            int anotherCustomerId =
                    ownerId == Integer.MAX_VALUE ? 1 : ownerId + 1;

            boolean cancelled = repository.cancelOrder(
                    orderId, anotherCustomerId
            );

            assertFalse(cancelled);
            assertEquals("PENDING", findOrderStatus(orderId));

        } finally {
            if (orderId > 0) {
                deleteTestOrder(orderId);
            }
        }
    }

    @Test
    void testCustomerCannotCancelPreparingOrder()
            throws SQLException {

        int orderId = 0;

        try {
            Order order = createValidOrder();
            int customerId = order.getCustomerId();

            orderId = repository.saveOrder(order);
            updateOrderStatus(orderId, "PREPARING");

            assertFalse(
                    repository.cancelOrder(orderId, customerId)
            );

            assertEquals(
                    "PREPARING",
                    findOrderStatus(orderId)
            );

        } finally {
            if (orderId > 0) {
                deleteTestOrder(orderId);
            }
        }
    }

    @Test
    void testCustomerCannotCancelTwice()
            throws SQLException {

        int orderId = 0;

        try {
            Order order = createValidOrder();
            int customerId = order.getCustomerId();

            orderId = repository.saveOrder(order);

            assertTrue(
                    repository.cancelOrder(orderId, customerId)
            );

            assertFalse(
                    repository.cancelOrder(orderId, customerId)
            );

            assertEquals(
                    "CANCELLED",
                    findOrderStatus(orderId)
            );

        } finally {
            if (orderId > 0) {
                deleteTestOrder(orderId);
            }
        }
    }

    @Test
    void testInvalidCustomerCancellationIds()
            throws SQLException {

        assertThrows(
                IllegalArgumentException.class,
                () -> repository.cancelOrder(0, 1)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> repository.cancelOrder(1, 0)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> repository.cancelOrder(-1, 1)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> repository.cancelOrder(1, -1)
        );
    }
}
