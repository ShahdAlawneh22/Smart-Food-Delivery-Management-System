
package com.delivery.persistence;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.delivery.domain.Driver;
import com.delivery.domain.DriverStatus;
import com.delivery.domain.MenuItem;
import com.delivery.domain.Order;
import com.delivery.domain.OrderItem;
import com.delivery.domain.OrderStatus;
import com.delivery.service.DriverAssignmentService;
import com.delivery.service.FastestDriverStrategy;
import com.delivery.service.NearestDriverStrategy;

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
                "SELECT delivery_zone FROM restaurants WHERE id = ?";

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

    private String findOrderStatus(int orderId)
            throws SQLException {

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

    // Used only to prepare database test conditions.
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

    private int createTestDriver(
            String name,
            String status,
            double distance,
            int minutes) throws SQLException {

        String sql =
                "INSERT INTO drivers "
                + "(name, status, distance_km, "
                + "estimated_arrival_minutes) "
                + "VALUES (?, ?, ?, ?) RETURNING id";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, status);
            ps.setDouble(3, distance);
            ps.setInt(4, minutes);

            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next());
                return rs.getInt("id");
            }
        }
    }

    private void deleteTestDriver(int driverId)
            throws SQLException {

        String sql = "DELETE FROM drivers WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, driverId);
            ps.executeUpdate();
        }
    }

    private String findDriverStatus(int driverId)
            throws SQLException {

        String sql = "SELECT status FROM drivers WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, driverId);

            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next(), "Test driver was not found");
                return rs.getString("status");
            }
        }
    }

    private Integer findAssignedDriver(int orderId)
            throws SQLException {

        String sql =
                "SELECT driver_id FROM orders WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, orderId);

            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next());
                return (Integer) rs.getObject("driver_id");
            }
        }
    }

    private void moveToReady(int orderId, int customerId)
            throws SQLException {

        assertTrue(repository.updateOrderStatus(
                orderId, customerId, OrderStatus.CONFIRMED));

        assertTrue(repository.updateOrderStatus(
                orderId, customerId, OrderStatus.PREPARING));

        assertTrue(repository.updateOrderStatus(
                orderId, customerId, OrderStatus.READY));
    }

    // ==================================================
    // US2.1 - Save Orders and Transaction Tests
    // ==================================================

    @Test
    void testSaveOrderAndItsItems() throws SQLException {
        Order order = createValidOrder();
        int orderId = 0;

        try {
            orderId = saveTestOrder(order);

            assertTrue(orderId > 0);
            assertEquals(1, countOrderItems(orderId));
            assertEquals("PENDING", findOrderStatus(orderId));

        } finally {
            if (orderId > 0) {
                deleteTestOrder(orderId);
            }
        }
    }

    @Test
    void testNullOrderIsRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> repository.saveOrder(
                        null, "Nablus", DELIVERY_ADDRESS)
        );
    }

    @Test
    void testRollbackWhenSavingOrderItemFails()
            throws SQLException {

        int customerId = findCustomerId();
        MenuItem existingItem = findAvailableMenuItem();

        String sql =
                "SELECT COALESCE(MAX(id), 0) + 1 FROM menu_items";

        int invalidMenuItemId;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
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

        Order order = new Order(
                1,
                customerId,
                existingItem.getRestaurantId(),
                List.of(new OrderItem(invalidItem, 1))
        );

        long before = countOrders();

        assertThrows(
                SQLException.class,
                () -> saveTestOrder(order)
        );

        assertEquals(
                before,
                countOrders(),
                "Order must not remain after failed item insert"
        );
    }

    // ==================================================
    // US2.2 - Reject unavailable menu items at save time
    // ==================================================

    @Test
    void testRejectsMenuItemThatBecameUnavailableBeforeSave()
            throws SQLException {

        String sql =
                "SELECT m.id, m.restaurant_id, m.name, m.price "
                + "FROM menu_items m "
                + "JOIN restaurants r ON r.id = m.restaurant_id "
                + "WHERE m.is_available = FALSE "
                + "AND r.is_open = TRUE "
                + "AND r.delivery_zone IS NOT NULL "
                + "ORDER BY m.id LIMIT 1";

        MenuItem staleMenuItem;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            assertTrue(rs.next(),
                    "Test requires an unavailable item "
                    + "in an open restaurant");

            staleMenuItem = new MenuItem(
                    rs.getInt("id"),
                    rs.getInt("restaurant_id"),
                    rs.getString("name"),
                    rs.getDouble("price"),
                    true
            );
        }

        Order order = new Order(
                1,
                findCustomerId(),
                staleMenuItem.getRestaurantId(),
                List.of(new OrderItem(staleMenuItem, 1))
        );

        long before = countOrders();
        int savedOrderId = 0;

        try {
            savedOrderId = saveTestOrder(order);

            fail("Unavailable menu item must be rejected");

        } catch (SQLException expected) {

            assertTrue(
                    expected.getMessage().contains("unavailable"),
                    "Rejection must explain unavailable item"
            );

            assertEquals(
                    before,
                    countOrders(),
                    "Rejected order must not remain in database"
            );

        } finally {

            if (savedOrderId > 0) {
                deleteTestOrder(savedOrderId);
            }
        }
    }


    // ==================================================
    // US2.4 - Order Cancellation
    // ==================================================

    @Test
    void testCancelPendingOrder() throws SQLException {
        Order order = createValidOrder();
        int orderId = 0;

        try {
            orderId = saveTestOrder(order);

            assertEquals("PENDING", findOrderStatus(orderId));

            assertTrue(repository.cancelOrder(
                    orderId, order.getCustomerId()));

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
                    orderId, order.getCustomerId()));

            assertFalse(repository.cancelOrder(
                    orderId, order.getCustomerId()));

            assertEquals("CANCELLED", findOrderStatus(orderId));

        } finally {
            if (orderId > 0) {
                deleteTestOrder(orderId);
            }
        }
    }

    @Test
    void testCannotCancelPreparingOrder()
            throws SQLException {

        Order order = createValidOrder();
        int orderId = 0;

        try {
            orderId = saveTestOrder(order);

            updateOrderStatus(orderId, "PREPARING");

            assertFalse(repository.cancelOrder(
                    orderId, order.getCustomerId()));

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

        assertFalse(repository.cancelOrder(
                Integer.MAX_VALUE, findCustomerId()));
    }

    // ==================================================
    // Customer Ownership Tests
    // ==================================================

    @Test
    void testCustomerCanCancelOwnPendingOrder()
            throws SQLException {

        Order order = createValidOrder();
        int orderId = 0;

        try {
            orderId = saveTestOrder(order);

            assertTrue(repository.cancelOrder(
                    orderId, order.getCustomerId()));

            assertEquals("CANCELLED", findOrderStatus(orderId));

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
                            ? 1 : ownerId + 1;

            assertFalse(repository.cancelOrder(
                    orderId, anotherCustomerId));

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
                    orderId, order.getCustomerId()));

            assertEquals("PREPARING", findOrderStatus(orderId));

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

            assertTrue(repository.cancelOrder(
                    orderId, order.getCustomerId()));

            assertFalse(repository.cancelOrder(
                    orderId, order.getCustomerId()));

            assertEquals("CANCELLED", findOrderStatus(orderId));

        } finally {
            if (orderId > 0) {
                deleteTestOrder(orderId);
            }
        }
    }

    @Test
    void testInvalidCustomerCancellationIds()
            throws SQLException {

        assertThrows(IllegalArgumentException.class,
                () -> repository.cancelOrder(0, 1));

        assertThrows(IllegalArgumentException.class,
                () -> repository.cancelOrder(1, 0));

        assertThrows(IllegalArgumentException.class,
                () -> repository.cancelOrder(-1, 1));

        assertThrows(IllegalArgumentException.class,
                () -> repository.cancelOrder(1, -1));
    }

    // ==================================================
    // US3.1 - Driver Assignment Tests
    // ==================================================

    @Test
    void testAssignAvailableDriverToOrder()
            throws SQLException {

        Order order = createValidOrder();
        int orderId = 0;
        int driverId = 0;

        try {
            driverId = createTestDriver(
                    "Test Driver", "AVAILABLE", 2.0, 5);

            orderId = saveTestOrder(order);

            assertTrue(repository.assignDriver(
                    orderId, driverId));

            assertEquals(
                    Integer.valueOf(driverId),
                    findAssignedDriver(orderId));

            assertEquals("BUSY", findDriverStatus(driverId));

        } finally {
            if (orderId > 0) {
                deleteTestOrder(orderId);
            }
            if (driverId > 0) {
                deleteTestDriver(driverId);
            }
        }
    }

    @Test
    void testBusyDriverCannotBeAssignedToOrder()
            throws SQLException {

        Order order = createValidOrder();
        int orderId = 0;
        int driverId = 0;

        try {
            driverId = createTestDriver(
                    "Busy Test Driver", "BUSY", 1.0, 4);

            orderId = saveTestOrder(order);

            assertFalse(repository.assignDriver(
                    orderId, driverId));

            assertNull(findAssignedDriver(orderId));
            assertEquals("BUSY", findDriverStatus(driverId));

        } finally {
            if (orderId > 0) {
                deleteTestOrder(orderId);
            }
            if (driverId > 0) {
                deleteTestDriver(driverId);
            }
        }
    }

    @Test
    void testCannotAssignTwoDriversToSameOrder()
            throws SQLException {

        Order order = createValidOrder();
        int orderId = 0;
        int firstDriverId = 0;
        int secondDriverId = 0;

        try {
            firstDriverId = createTestDriver(
                    "First Test Driver", "AVAILABLE", 2.0, 5);

            secondDriverId = createTestDriver(
                    "Second Test Driver", "AVAILABLE", 2.0, 5);

            orderId = saveTestOrder(order);

            assertTrue(repository.assignDriver(
                    orderId, firstDriverId));

            assertFalse(repository.assignDriver(
                    orderId, secondDriverId));

            assertEquals(
                    Integer.valueOf(firstDriverId),
                    findAssignedDriver(orderId));

            assertEquals(
                    "AVAILABLE",
                    findDriverStatus(secondDriverId));

        } finally {
            if (orderId > 0) {
                deleteTestOrder(orderId);
            }
            if (firstDriverId > 0) {
                deleteTestDriver(firstDriverId);
            }
            if (secondDriverId > 0) {
                deleteTestDriver(secondDriverId);
            }
        }
    }

    @Test
    void testCannotAssignSameDriverToTwoOrders()
            throws SQLException {

        Order order = createValidOrder();
        int firstOrderId = 0;
        int secondOrderId = 0;
        int driverId = 0;

        try {
            driverId = createTestDriver(
                    "Shared Test Driver", "AVAILABLE", 2.0, 5);

            firstOrderId = saveTestOrder(order);
            secondOrderId = saveTestOrder(order);

            assertTrue(repository.assignDriver(
                    firstOrderId, driverId));

            assertFalse(repository.assignDriver(
                    secondOrderId, driverId));

            assertEquals(
                    Integer.valueOf(driverId),
                    findAssignedDriver(firstOrderId));

            assertNull(findAssignedDriver(secondOrderId));
            assertEquals("BUSY", findDriverStatus(driverId));

        } finally {
            if (firstOrderId > 0) {
                deleteTestOrder(firstOrderId);
            }
            if (secondOrderId > 0) {
                deleteTestOrder(secondOrderId);
            }
            if (driverId > 0) {
                deleteTestDriver(driverId);
            }
        }
    }

    @Test
    void testNearestStrategyAssignsDriverInDatabase()
            throws SQLException {

        Order order = createValidOrder();
        int orderId = 0;
        int driverId = 0;

        try {
            driverId = createTestDriver(
                    "Nearest Integration Driver",
                    "AVAILABLE", 0.1, 2);

            orderId = saveTestOrder(order);

            DriverAssignmentService service =
                    new DriverAssignmentService();

            int selectedId = service.assignDriver(
                    orderId, new NearestDriverStrategy());

            assertEquals(driverId, selectedId);
            assertEquals(
                    Integer.valueOf(driverId),
                    findAssignedDriver(orderId));
            assertEquals("BUSY", findDriverStatus(driverId));

        } finally {
            if (orderId > 0) {
                deleteTestOrder(orderId);
            }
            if (driverId > 0) {
                deleteTestDriver(driverId);
            }
        }
    }

    @Test
    void testFastestStrategyAssignsDriverInDatabase()
            throws SQLException {

        Order order = createValidOrder();
        int orderId = 0;
        int driverId = 0;

        try {
            driverId = createTestDriver(
                    "Fastest Integration Driver",
                    "AVAILABLE", 3.0, 1);

            orderId = saveTestOrder(order);

            DriverRepository driverRepo =
                    mock(DriverRepository.class);

            when(driverRepo.findAvailableDrivers()).thenReturn(
                    List.of(
                            new Driver(
                                    driverId,
                                    "Fastest Integration Driver",
                                    DriverStatus.AVAILABLE,
                                    3.0, 1),
                            new Driver(
                                    999,
                                    "Slower Driver",
                                    DriverStatus.AVAILABLE,
                                    1.0, 15)
                    )
            );

            DriverAssignmentService service =
                    new DriverAssignmentService(
                            driverRepo, repository);

            int selectedId = service.assignDriver(
                    orderId, new FastestDriverStrategy());

            assertEquals(driverId, selectedId);
            assertEquals(
                    Integer.valueOf(driverId),
                    findAssignedDriver(orderId));
            assertEquals("BUSY", findDriverStatus(driverId));

        } finally {
            if (orderId > 0) {
                deleteTestOrder(orderId);
            }
            if (driverId > 0) {
                deleteTestDriver(driverId);
            }
        }
    }

    // ==================================================
    // Sprint 4 - US4.1 Order Status Transitions
    // ==================================================

    @Test
    void testOrderStatusTransitionsInDatabase()
            throws SQLException {

        Order order = createValidOrder();
        int orderId = 0;

        try {
            orderId = saveTestOrder(order);
            int customerId = order.getCustomerId();

            assertEquals("PENDING", findOrderStatus(orderId));

            // Skipping CONFIRMED must be rejected.
            assertFalse(repository.updateOrderStatus(
                    orderId, customerId, OrderStatus.PREPARING));

            assertEquals("PENDING", findOrderStatus(orderId));

            // PENDING -> CONFIRMED
            assertTrue(repository.updateOrderStatus(
                    orderId, customerId, OrderStatus.CONFIRMED));

            assertEquals("CONFIRMED", findOrderStatus(orderId));

            // CONFIRMED -> PREPARING
            assertTrue(repository.updateOrderStatus(
                    orderId, customerId, OrderStatus.PREPARING));

            assertEquals("PREPARING", findOrderStatus(orderId));

            // PREPARING -> READY
            assertTrue(repository.updateOrderStatus(
                    orderId, customerId, OrderStatus.READY));

            assertEquals("READY", findOrderStatus(orderId));

            // Cannot skip OUT_FOR_DELIVERY.
            assertFalse(repository.updateOrderStatus(
                    orderId, customerId, OrderStatus.DELIVERED));

            assertEquals("READY", findOrderStatus(orderId));

            // A driver must be assigned first.
            assertFalse(repository.updateOrderStatus(
                    orderId, customerId,
                    OrderStatus.OUT_FOR_DELIVERY));

            assertEquals("READY", findOrderStatus(orderId));

        } finally {
            if (orderId > 0) {
                deleteTestOrder(orderId);
            }
        }
    }

    @Test
    void testOrderCanGoOutForDeliveryWithAssignedDriver()
            throws SQLException {

        Order order = createValidOrder();
        int orderId = 0;
        int driverId = 0;

        try {
            driverId = createTestDriver(
                    "Delivery Status Test Driver",
                    "AVAILABLE", 2.0, 5);

            orderId = saveTestOrder(order);
            int customerId = order.getCustomerId();

            assertTrue(repository.assignDriver(
                    orderId, driverId));

            // Includes CONFIRMED in Sprint 4.
            moveToReady(orderId, customerId);

            assertTrue(repository.updateOrderStatus(
                    orderId, customerId,
                    OrderStatus.OUT_FOR_DELIVERY));

            assertEquals(
                    "OUT_FOR_DELIVERY",
                    findOrderStatus(orderId));

            assertTrue(repository.updateOrderStatus(
                    orderId, customerId, OrderStatus.DELIVERED));

            assertEquals("DELIVERED", findOrderStatus(orderId));

            // Delivered orders are final.
            assertFalse(repository.updateOrderStatus(
                    orderId, customerId, OrderStatus.PREPARING));

        } finally {
            if (orderId > 0) {
                deleteTestOrder(orderId);
            }
            if (driverId > 0) {
                deleteTestDriver(driverId);
            }
        }
    }

    @Test
    void testDriverBecomesAvailableAfterDelivery()
            throws SQLException {

        Order order = createValidOrder();
        int orderId = 0;
        int driverId = 0;

        try {
            driverId = createTestDriver(
                    "Release Test Driver",
                    "AVAILABLE", 2.0, 5);

            orderId = saveTestOrder(order);
            int customerId = order.getCustomerId();

            assertTrue(repository.assignDriver(
                    orderId, driverId));

            assertEquals("BUSY", findDriverStatus(driverId));

            // PENDING -> CONFIRMED -> PREPARING -> READY
            moveToReady(orderId, customerId);

            assertTrue(repository.updateOrderStatus(
                    orderId, customerId,
                    OrderStatus.OUT_FOR_DELIVERY));

            assertTrue(repository.updateOrderStatus(
                    orderId, customerId,
                    OrderStatus.DELIVERED));

            assertEquals("DELIVERED", findOrderStatus(orderId));

            // Driver must be released after delivery.
            assertEquals(
                    "AVAILABLE",
                    findDriverStatus(driverId));

            assertFalse(repository.updateOrderStatus(
                    orderId, customerId, OrderStatus.PREPARING));

        } finally {
            if (orderId > 0) {
                deleteTestOrder(orderId);
            }
            if (driverId > 0) {
                deleteTestDriver(driverId);
            }
        }
    }
}
