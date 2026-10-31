
package com.delivery.persistence;

import static org.junit.jupiter.api.Assertions.*;
import com.delivery.domain.OrderStatus;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.delivery.domain.MenuItem;
import com.delivery.domain.Order;
import com.delivery.domain.OrderItem;
import com.delivery.service.DriverAssignmentService;
import com.delivery.service.NearestDriverStrategy;
import static org.mockito.Mockito.*;

import com.delivery.domain.Driver;
import com.delivery.domain.DriverStatus;
import com.delivery.persistence.DriverRepository;
import com.delivery.service.FastestDriverStrategy;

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
 // ==============================================
 // US3.1 - Driver Assignment Integration Test
 // ==============================================

 @Test
 void testAssignAvailableDriverToOrder() throws SQLException {

     Order order = createValidOrder();

     int orderId = 0;
     int driverId = 0;

     try {
         // Create a separate test driver
         String insertDriverSql =
                 "INSERT INTO drivers "
                 + "(name, status, distance_km, estimated_arrival_minutes) "
                 + "VALUES ('Test Driver', 'AVAILABLE', 2.0, 5) "
                 + "RETURNING id";

         try (Connection con = DatabaseConnection.getConnection();
              PreparedStatement ps =
                      con.prepareStatement(insertDriverSql);
              ResultSet rs = ps.executeQuery()) {

             assertTrue(rs.next());
             driverId = rs.getInt("id");
         }

         // Create a separate test order
         orderId = saveTestOrder(order);

         // Assign driver to order
         boolean assigned = repository.assignDriver(orderId, driverId);

         assertTrue(assigned);

         // Check driver status and order assignment
         String sql =
                 "SELECT o.driver_id, d.status "
                 + "FROM orders o "
                 + "JOIN drivers d ON o.driver_id = d.id "
                 + "WHERE o.id = ?";

         try (Connection con = DatabaseConnection.getConnection();
              PreparedStatement ps = con.prepareStatement(sql)) {

             ps.setInt(1, orderId);

             try (ResultSet rs = ps.executeQuery()) {

                 assertTrue(rs.next());

                 assertEquals(driverId, rs.getInt("driver_id"));
                 assertEquals("BUSY", rs.getString("status"));
             }
         }

     } finally {

         // Delete test order first because it references the driver
         if (orderId > 0) {
             deleteTestOrder(orderId);
         }

         // Delete the temporary driver
         if (driverId > 0) {
             try (Connection con = DatabaseConnection.getConnection();
                  PreparedStatement ps = con.prepareStatement(
                          "DELETE FROM drivers WHERE id = ?")) {

                 ps.setInt(1, driverId);
                 ps.executeUpdate();
             }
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
         String insertSql =
                 "INSERT INTO drivers "
                 + "(name, status, distance_km, estimated_arrival_minutes) "
                 + "VALUES ('Busy Test Driver', 'BUSY', 1.0, 4) "
                 + "RETURNING id";

         try (Connection con = DatabaseConnection.getConnection();
              PreparedStatement ps = con.prepareStatement(insertSql);
              ResultSet rs = ps.executeQuery()) {

             assertTrue(rs.next());
             driverId = rs.getInt("id");
         }

         orderId = saveTestOrder(order);

         // A busy driver must not be assigned
         boolean assigned = repository.assignDriver(orderId, driverId);

         assertFalse(assigned);

         // The order must remain without a driver
         String checkSql =
                 "SELECT driver_id FROM orders WHERE id = ?";

         try (Connection con = DatabaseConnection.getConnection();
              PreparedStatement ps = con.prepareStatement(checkSql)) {

             ps.setInt(1, orderId);

             try (ResultSet rs = ps.executeQuery()) {
                 assertTrue(rs.next());
                 assertNull(rs.getObject("driver_id"));
             }
         }

         // The driver's status must remain BUSY
         String statusSql =
                 "SELECT status FROM drivers WHERE id = ?";

         try (Connection con = DatabaseConnection.getConnection();
              PreparedStatement ps = con.prepareStatement(statusSql)) {

             ps.setInt(1, driverId);

             try (ResultSet rs = ps.executeQuery()) {
                 assertTrue(rs.next());
                 assertEquals("BUSY", rs.getString("status"));
             }
         }

     } finally {

         // Delete the temporary order first
         if (orderId > 0) {
             deleteTestOrder(orderId);
         }

         // Delete the temporary driver
         if (driverId > 0) {
             try (Connection con = DatabaseConnection.getConnection();
                  PreparedStatement ps = con.prepareStatement(
                          "DELETE FROM drivers WHERE id = ?")) {

                 ps.setInt(1, driverId);
                 ps.executeUpdate();
             }
         }
     }
 }
 
 @Test
 void testCannotAssignTwoDriversToSameOrder() throws SQLException {

     Order order = createValidOrder();

     int orderId = 0;
     int firstDriverId = 0;
     int secondDriverId = 0;

     try {
         String insertSql =
                 "INSERT INTO drivers "
                 + "(name, status, distance_km, estimated_arrival_minutes) "
                 + "VALUES (?, 'AVAILABLE', 2.0, 5) RETURNING id";

         // Create two temporary available drivers
         try (Connection con = DatabaseConnection.getConnection();
              PreparedStatement ps = con.prepareStatement(insertSql)) {

             ps.setString(1, "First Test Driver");

             try (ResultSet rs = ps.executeQuery()) {
                 assertTrue(rs.next());
                 firstDriverId = rs.getInt(1);
             }

             ps.setString(1, "Second Test Driver");

             try (ResultSet rs = ps.executeQuery()) {
                 assertTrue(rs.next());
                 secondDriverId = rs.getInt(1);
             }
         }

         orderId = saveTestOrder(order);

         // First assignment succeeds
         assertTrue(repository.assignDriver(orderId, firstDriverId));

         // Second assignment must be rejected
         assertFalse(repository.assignDriver(orderId, secondDriverId));

         String checkOrderSql =
                 "SELECT driver_id FROM orders WHERE id = ?";

         try (Connection con = DatabaseConnection.getConnection();
              PreparedStatement ps = con.prepareStatement(checkOrderSql)) {

             ps.setInt(1, orderId);

             try (ResultSet rs = ps.executeQuery()) {
                 assertTrue(rs.next());
                 assertEquals(firstDriverId, rs.getInt("driver_id"));
             }
         }

         String checkDriverSql =
                 "SELECT status FROM drivers WHERE id = ?";

         try (Connection con = DatabaseConnection.getConnection();
              PreparedStatement ps = con.prepareStatement(checkDriverSql)) {

             ps.setInt(1, secondDriverId);

             try (ResultSet rs = ps.executeQuery()) {
                 assertTrue(rs.next());
                 assertEquals("AVAILABLE", rs.getString("status"));
             }
         }

     } finally {

         if (orderId > 0) {
             deleteTestOrder(orderId);
         }

         String deleteSql = "DELETE FROM drivers WHERE id = ?";

         try (Connection con = DatabaseConnection.getConnection();
              PreparedStatement ps = con.prepareStatement(deleteSql)) {

             if (firstDriverId > 0) {
                 ps.setInt(1, firstDriverId);
                 ps.executeUpdate();
             }

             if (secondDriverId > 0) {
                 ps.setInt(1, secondDriverId);
                 ps.executeUpdate();
             }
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
         String insertDriverSql =
                 "INSERT INTO drivers "
                 + "(name, status, distance_km, estimated_arrival_minutes) "
                 + "VALUES ('Shared Test Driver', 'AVAILABLE', 2.0, 5) "
                 + "RETURNING id";

         try (Connection con = DatabaseConnection.getConnection();
              PreparedStatement ps = con.prepareStatement(insertDriverSql);
              ResultSet rs = ps.executeQuery()) {

             assertTrue(rs.next());
             driverId = rs.getInt("id");
         }

         firstOrderId = saveTestOrder(order);
         secondOrderId = saveTestOrder(order);

         // Assign the driver to the first order
         assertTrue(repository.assignDriver(firstOrderId, driverId));

         // The same driver cannot be assigned to another order
         assertFalse(repository.assignDriver(secondOrderId, driverId));

         String checkOrdersSql =
                 "SELECT id, driver_id FROM orders "
                 + "WHERE id IN (?, ?)";

         try (Connection con = DatabaseConnection.getConnection();
              PreparedStatement ps = con.prepareStatement(checkOrdersSql)) {

             ps.setInt(1, firstOrderId);
             ps.setInt(2, secondOrderId);

             try (ResultSet rs = ps.executeQuery()) {

                 int checkedOrders = 0;

                 while (rs.next()) {
                     checkedOrders++;

                     if (rs.getInt("id") == firstOrderId) {
                         assertEquals(driverId, rs.getInt("driver_id"));
                     } else {
                         assertNull(rs.getObject("driver_id"));
                     }
                 }

                 assertEquals(2, checkedOrders);
             }
         }

         String checkDriverSql =
                 "SELECT status FROM drivers WHERE id = ?";

         try (Connection con = DatabaseConnection.getConnection();
              PreparedStatement ps = con.prepareStatement(checkDriverSql)) {

             ps.setInt(1, driverId);

             try (ResultSet rs = ps.executeQuery()) {
                 assertTrue(rs.next());
                 assertEquals("BUSY", rs.getString("status"));
             }
         }

     } finally {

         // Delete orders before deleting their driver
         if (firstOrderId > 0) {
             deleteTestOrder(firstOrderId);
         }

         if (secondOrderId > 0) {
             deleteTestOrder(secondOrderId);
         }

         if (driverId > 0) {
             try (Connection con = DatabaseConnection.getConnection();
                  PreparedStatement ps = con.prepareStatement(
                          "DELETE FROM drivers WHERE id = ?")) {

                 ps.setInt(1, driverId);
                 ps.executeUpdate();
             }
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
         String insertSql =
                 "INSERT INTO drivers "
                 + "(name, status, distance_km, estimated_arrival_minutes) "
                 + "VALUES ('Nearest Integration Driver', "
                 + "'AVAILABLE', 0.1, 2) RETURNING id";

         try (Connection con = DatabaseConnection.getConnection();
              PreparedStatement ps = con.prepareStatement(insertSql);
              ResultSet rs = ps.executeQuery()) {

             assertTrue(rs.next());
             driverId = rs.getInt(1);
         }

         orderId = saveTestOrder(order);

         DriverAssignmentService service =
                 new DriverAssignmentService();

         int selectedId = service.assignDriver(
                 orderId, new NearestDriverStrategy());

         assertEquals(driverId, selectedId);

         String checkSql =
                 "SELECT o.driver_id, d.status "
                 + "FROM orders o "
                 + "JOIN drivers d ON o.driver_id = d.id "
                 + "WHERE o.id = ?";

         try (Connection con = DatabaseConnection.getConnection();
              PreparedStatement ps = con.prepareStatement(checkSql)) {

             ps.setInt(1, orderId);

             try (ResultSet rs = ps.executeQuery()) {
                 assertTrue(rs.next());
                 assertEquals(driverId, rs.getInt("driver_id"));
                 assertEquals("BUSY", rs.getString("status"));
             }
         }

     } finally {

         if (orderId > 0) {
             deleteTestOrder(orderId);
         }

         if (driverId > 0) {
             try (Connection con = DatabaseConnection.getConnection();
                  PreparedStatement ps = con.prepareStatement(
                          "DELETE FROM drivers WHERE id = ?")) {

                 ps.setInt(1, driverId);
                 ps.executeUpdate();
             }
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
         String insertSql =
                 "INSERT INTO drivers "
                 + "(name, status, distance_km, estimated_arrival_minutes) "
                 + "VALUES ('Fastest Integration Driver', "
                 + "'AVAILABLE', 3.0, 1) RETURNING id";

         try (Connection con = DatabaseConnection.getConnection();
              PreparedStatement ps = con.prepareStatement(insertSql);
              ResultSet rs = ps.executeQuery()) {

             assertTrue(rs.next());
             driverId = rs.getInt(1);
         }

         orderId = saveTestOrder(order);

         DriverRepository driverRepo = mock(DriverRepository.class);

         when(driverRepo.findAvailableDrivers()).thenReturn(
                 List.of(
                     new Driver(driverId, "Fastest Integration Driver",
                             DriverStatus.AVAILABLE, 3.0, 1),
                     new Driver(999, "Slower Driver",
                             DriverStatus.AVAILABLE, 1.0, 15)
                 )
         );

         DriverAssignmentService service =
                 new DriverAssignmentService(driverRepo, repository);

         int selectedId = service.assignDriver(
                 orderId, new FastestDriverStrategy());

         assertEquals(driverId, selectedId);

         String checkSql =
                 "SELECT o.driver_id, d.status "
                 + "FROM orders o "
                 + "JOIN drivers d ON o.driver_id = d.id "
                 + "WHERE o.id = ?";

         try (Connection con = DatabaseConnection.getConnection();
              PreparedStatement ps = con.prepareStatement(checkSql)) {

             ps.setInt(1, orderId);

             try (ResultSet rs = ps.executeQuery()) {
                 assertTrue(rs.next());
                 assertEquals(driverId, rs.getInt("driver_id"));
                 assertEquals("BUSY", rs.getString("status"));
             }
         }

     } finally {

         if (orderId > 0) {
             deleteTestOrder(orderId);
         }

         if (driverId > 0) {
             try (Connection con = DatabaseConnection.getConnection();
                  PreparedStatement ps = con.prepareStatement(
                          "DELETE FROM drivers WHERE id = ?")) {

                 ps.setInt(1, driverId);
                 ps.executeUpdate();
             }
         }
     }
 }
 
 @Test
 void testOrderStatusTransitionsInDatabase()
         throws SQLException {

     Order order = createValidOrder();
     int orderId = 0;

     try {
         orderId = saveTestOrder(order);
         int customerId = order.getCustomerId();

         // New order starts as PENDING
         assertEquals("PENDING", findOrderStatus(orderId));

         // PENDING -> PREPARING
         assertTrue(repository.updateOrderStatus(
                 orderId, customerId, OrderStatus.PREPARING));

         assertEquals("PREPARING", findOrderStatus(orderId));

         // PREPARING -> READY
         assertTrue(repository.updateOrderStatus(
                 orderId, customerId, OrderStatus.READY));

         assertEquals("READY", findOrderStatus(orderId));

         // READY -> DELIVERED directly is not allowed
         assertFalse(repository.updateOrderStatus(
                 orderId, customerId, OrderStatus.DELIVERED));

         // Status must remain READY
         assertEquals("READY", findOrderStatus(orderId));

         // OUT_FOR_DELIVERY requires an assigned driver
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
         String insertDriverSql =
                 "INSERT INTO drivers "
                 + "(name, status, distance_km, estimated_arrival_minutes) "
                 + "VALUES ('Delivery Status Test Driver', "
                 + "'AVAILABLE', 2.0, 5) RETURNING id";

         try (Connection con = DatabaseConnection.getConnection();
              PreparedStatement ps = con.prepareStatement(insertDriverSql);
              ResultSet rs = ps.executeQuery()) {

             assertTrue(rs.next());
             driverId = rs.getInt(1);
         }

         orderId = saveTestOrder(order);

         int customerId = order.getCustomerId();

         // Assign a driver to the order
         assertTrue(repository.assignDriver(orderId, driverId));

         // Move the order through valid statuses
         assertTrue(repository.updateOrderStatus(
                 orderId, customerId, OrderStatus.PREPARING));

         assertTrue(repository.updateOrderStatus(
                 orderId, customerId, OrderStatus.READY));

         assertTrue(repository.updateOrderStatus(
                 orderId, customerId, OrderStatus.OUT_FOR_DELIVERY));

         assertEquals("OUT_FOR_DELIVERY", findOrderStatus(orderId));

         // Complete the delivery
         assertTrue(repository.updateOrderStatus(
                 orderId, customerId, OrderStatus.DELIVERED));

         assertEquals("DELIVERED", findOrderStatus(orderId));

         // Delivered orders cannot be changed again
         assertFalse(repository.updateOrderStatus(
                 orderId, customerId, OrderStatus.PREPARING));

     } finally {

         // Delete the test order before its driver
         if (orderId > 0) {
             deleteTestOrder(orderId);
         }

         if (driverId > 0) {
             try (Connection con = DatabaseConnection.getConnection();
                  PreparedStatement ps = con.prepareStatement(
                          "DELETE FROM drivers WHERE id = ?")) {

                 ps.setInt(1, driverId);
                 ps.executeUpdate();
             }
         }
     }
 }
 
 

 // Sprint 3 - Release driver automatically after delivery
 @Test
 void testDriverBecomesAvailableAfterDelivery()
         throws SQLException {

     Order order = createValidOrder();

     int orderId = 0;
     int driverId = 0;

     try {
         // Create a temporary driver for this test
         String insertDriverSql =
                 "INSERT INTO drivers "
                 + "(name, status, distance_km, "
                 + "estimated_arrival_minutes) "
                 + "VALUES (?, 'AVAILABLE', 2.0, 5) "
                 + "RETURNING id";

         try (Connection con = DatabaseConnection.getConnection();
              PreparedStatement ps =
                      con.prepareStatement(insertDriverSql)) {

             ps.setString(1, "Release Test Driver");

             try (ResultSet rs = ps.executeQuery()) {
                 assertTrue(rs.next());
                 driverId = rs.getInt("id");
             }
         }

         // Create a separate test order
         orderId = saveTestOrder(order);
         int customerId = order.getCustomerId();

         // Assign the driver
         assertTrue(repository.assignDriver(orderId, driverId));

         // Verify driver becomes BUSY
         assertEquals("BUSY", findDriverStatus(driverId));

         // Move the order through valid statuses
         assertTrue(repository.updateOrderStatus(
                 orderId, customerId, OrderStatus.PREPARING));

         assertTrue(repository.updateOrderStatus(
                 orderId, customerId, OrderStatus.READY));

         assertTrue(repository.updateOrderStatus(
                 orderId, customerId,
                 OrderStatus.OUT_FOR_DELIVERY));

         // Complete the delivery
         assertTrue(repository.updateOrderStatus(
                 orderId, customerId, OrderStatus.DELIVERED));

         // Verify both database changes
         assertEquals("DELIVERED", findOrderStatus(orderId));

         assertEquals("AVAILABLE", findDriverStatus(driverId));

         // A delivered order cannot be updated again
         assertFalse(repository.updateOrderStatus(
                 orderId, customerId, OrderStatus.PREPARING));

     } finally {

         // Remove test order before deleting its driver
         if (orderId > 0) {
             deleteTestOrder(orderId);
         }

         if (driverId > 0) {
             try (Connection con =
                          DatabaseConnection.getConnection();
                  PreparedStatement ps =
                          con.prepareStatement(
                                  "DELETE FROM drivers WHERE id = ?")) {

                 ps.setInt(1, driverId);
                 ps.executeUpdate();
             }
         }
     }
 }

 // Helper method - read the driver's current status
 private String findDriverStatus(int driverId)
         throws SQLException {

     String sql =
             "SELECT status FROM drivers WHERE id = ?";

     try (Connection con = DatabaseConnection.getConnection();
          PreparedStatement ps = con.prepareStatement(sql)) {

         ps.setInt(1, driverId);

         try (ResultSet rs = ps.executeQuery()) {
             assertTrue(rs.next(), "Test driver was not found");
             return rs.getString("status");
         }
     }
 }

}
