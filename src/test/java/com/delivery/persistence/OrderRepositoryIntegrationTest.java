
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

    private static final String DELIVERY_ADDRESS =
            "Rafidia Street, Building 12";

    private int findCustomerId() throws SQLException {

        String sql =
                "SELECT id FROM users WHERE username = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "customer");

            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next(), "Test customer is missing");
                return rs.getInt("id");
            }
        }
    }

    private MenuItem findAvailableMenuItem() throws SQLException {

        String sql =
                "SELECT m.id, m.restaurant_id, m.name, "
                + "m.price, m.is_available "
                + "FROM menu_items m "
                + "JOIN restaurants r ON r.id = m.restaurant_id "
                + "WHERE m.is_available = TRUE "
                + "AND r.is_open = TRUE "
                + "AND r.delivery_zone IS NOT NULL "
                + "ORDER BY m.id LIMIT 1";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            assertTrue(
                    rs.next(),
                    "No available item with delivery policy found"
            );

            return new MenuItem(
                    rs.getInt("id"),
                    rs.getInt("restaurant_id"),
                    rs.getString("name"),
                    rs.getDouble("price"),
                    rs.getBoolean("is_available")
            );
        }
    }

    private String findDeliveryZone(int restaurantId)
            throws SQLException {

        String sql =
                "SELECT delivery_zone FROM restaurants "
                + "WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, restaurantId);

            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next(), "Restaurant not found");

                String zone = rs.getString("delivery_zone");

                assertNotNull(zone, "Delivery zone is missing");
                assertFalse(zone.isBlank());

                return zone;
            }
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

    // Save using delivery information instead of legacy method
    private int saveTestOrder(Order order) throws SQLException {

        return repository.saveOrder(
                order,
                findDeliveryZone(order.getRestaurantId()),
                DELIVERY_ADDRESS
        );
    }

    private int countOrderItems(int orderId) throws SQLException {

        String sql =
                "SELECT COUNT(*) FROM order_items WHERE order_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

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

        String sql =
                "SELECT status FROM orders WHERE id = ?";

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

        String sql =
                "UPDATE orders SET status = ? WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, orderId);

            assertEquals(1, ps.executeUpdate());
        }
    }

    private void deleteTestOrder(int orderId) throws SQLException {

        String sql = "DELETE FROM orders WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, orderId);
            ps.executeUpdate();
        }
    }

    // ==============================================
    // US2.1 - Save Orders and Transaction Tests
    // ==============================================

    @Test
    void testSaveOrderAndItsItems() throws SQLException {

        Order order = createValidOrder();
        int savedOrderId = 0;

        try {
            savedOrderId = saveTestOrder(order);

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
                () -> repository.saveOrder(
                        null,
                        "Nablus",
                        DELIVERY_ADDRESS
                )
        );
    }

    @Test
    void testRollbackWhenSavingOrderItemFails()
            throws SQLException {

        int customerId = findCustomerId();
        MenuItem existingItem = findAvailableMenuItem();

        String invalidIdSql =
                "SELECT COALESCE(MAX(id), 0) + 1 "
                + "FROM menu_items";

        int invalidMenuItemId;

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
                () -> saveTestOrder(order)
        );

        long ordersAfter = countOrders();

        assertEquals(
                ordersBefore,
                ordersAfter,
                "Order must not remain saved after a failed item insert"
        );
    }

    // ==============================================
    // US2.4 - Order Cancellation
    // ==============================================

    @Test
    void testCancelPendingOrder() throws SQLException {

        Order order = createValidOrder();
        int orderId = 0;

        try {
            orderId = saveTestOrder(order);

            assertEquals("PENDING", findOrderStatus(orderId));

            boolean cancelled = repository.cancelOrder(
                    orderId,
                    order.getCustomerId()
            );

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

        Order order = createValidOrder();
        int orderId = 0;

        try {
            orderId = saveTestOrder(order);

            assertTrue(repository.cancelOrder(
                    orderId,
                    order.getCustomerId()
            ));

            assertFalse(repository.cancelOrder(
                    orderId,
                    order.getCustomerId()
            ));

            assertEquals("CANCELLED", findOrderStatus(orderId));

        } finally {
            if (orderId > 0) {
                deleteTestOrder(orderId);
            }
        }
    }

    @Test
    void testCannotCancelPreparingOrder() throws SQLException {

        Order order = createValidOrder();
        int orderId = 0;

        try {
            orderId = saveTestOrder(order);

            updateOrderStatus(orderId, "PREPARING");

            assertFalse(repository.cancelOrder(
                    orderId,
                    order.getCustomerId()
            ));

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
                repository.cancelOrder(
                        Integer.MAX_VALUE,
                        findCustomerId()
                )
        );
    }

    // ==============================================
    // Customer Ownership Tests
    // ==============================================

    @Test
    void testCustomerCanCancelOwnPendingOrder()
            throws SQLException {

        Order order = createValidOrder();
        int orderId = 0;

        try {
            orderId = saveTestOrder(order);

            int customerId = order.getCustomerId();

            assertTrue(repository.cancelOrder(
                    orderId,
                    customerId
            ));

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

        Order order = createValidOrder();
        int orderId = 0;

        try {
            orderId = saveTestOrder(order);

            int ownerId = order.getCustomerId();

            int anotherCustomerId =
                    ownerId == Integer.MAX_VALUE
                            ? 1
                            : ownerId + 1;

            boolean cancelled = repository.cancelOrder(
                    orderId,
                    anotherCustomerId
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

        Order order = createValidOrder();
        int orderId = 0;

        try {
            orderId = saveTestOrder(order);

            updateOrderStatus(orderId, "PREPARING");

            assertFalse(repository.cancelOrder(
                    orderId,
                    order.getCustomerId()
            ));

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

        Order order = createValidOrder();
        int orderId = 0;

        try {
            orderId = saveTestOrder(order);

            int customerId = order.getCustomerId();

            assertTrue(repository.cancelOrder(
                    orderId,
                    customerId
            ));

            assertFalse(repository.cancelOrder(
                    orderId,
                    customerId
            ));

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
