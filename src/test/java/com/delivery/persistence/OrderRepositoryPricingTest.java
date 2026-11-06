
package com.delivery.persistence;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.delivery.domain.MenuItem;
import com.delivery.domain.Order;
import com.delivery.domain.OrderItem;

class OrderRepositoryPricingTest {

    private static final String ADDRESS =
            "Rafidia Street, Building 12";

    private final OrderRepository repository =
            new OrderRepository();

    private Order createValidOrder() throws SQLException {

        String menuSql =
                "SELECT m.id, m.restaurant_id, m.name, "
                + "m.price, m.is_available "
                + "FROM menu_items m "
                + "JOIN restaurants r "
                + "ON r.id = m.restaurant_id "
                + "WHERE m.is_available = TRUE "
                + "AND r.is_open = TRUE "
                + "AND r.delivery_zone IS NOT NULL "
                + "ORDER BY m.id LIMIT 1";

        String customerSql =
                "SELECT id FROM users "
                + "WHERE username = 'customer'";

        int customerId;

        try (Connection con =
                     DatabaseConnection.getConnection();
             PreparedStatement ps =
                     con.prepareStatement(customerSql);
             ResultSet rs = ps.executeQuery()) {

            assertTrue(rs.next(), "Test customer is missing");
            customerId = rs.getInt("id");
        }

        try (Connection con =
                     DatabaseConnection.getConnection();
             PreparedStatement ps =
                     con.prepareStatement(menuSql);
             ResultSet rs = ps.executeQuery()) {

            assertTrue(
                    rs.next(),
                    "No available menu item was found"
            );

            MenuItem menuItem = new MenuItem(
                    rs.getInt("id"),
                    rs.getInt("restaurant_id"),
                    rs.getString("name"),
                    rs.getDouble("price"),
                    rs.getBoolean("is_available")
            );

            return new Order(
                    1,
                    customerId,
                    menuItem.getRestaurantId(),
                    List.of(new OrderItem(menuItem, 2))
            );
        }
    }

    private String findDeliveryZone(int restaurantId)
            throws SQLException {

        String sql =
                "SELECT delivery_zone FROM restaurants "
                + "WHERE id = ?";

        try (Connection con =
                     DatabaseConnection.getConnection();
             PreparedStatement ps =
                     con.prepareStatement(sql)) {

            ps.setInt(1, restaurantId);

            try (ResultSet rs = ps.executeQuery()) {

                assertTrue(rs.next());

                String zone = rs.getString(1);

                assertNotNull(zone);
                assertFalse(zone.isBlank());

                return zone;
            }
        }
    }

    private BigDecimal findSavedTotal(int orderId)
            throws SQLException {

        String sql =
                "SELECT total_amount FROM orders WHERE id = ?";

        try (Connection con =
                     DatabaseConnection.getConnection();
             PreparedStatement ps =
                     con.prepareStatement(sql)) {

            ps.setInt(1, orderId);

            try (ResultSet rs = ps.executeQuery()) {

                assertTrue(
                        rs.next(),
                        "Saved order was not found"
                );

                return rs.getBigDecimal("total_amount");
            }
        }
    }

    private BigDecimal findSavedDeliveryFee(int orderId)
            throws SQLException {

        String sql =
                "SELECT delivery_fee FROM orders WHERE id = ?";

        try (Connection con =
                     DatabaseConnection.getConnection();
             PreparedStatement ps =
                     con.prepareStatement(sql)) {

            ps.setInt(1, orderId);

            try (ResultSet rs = ps.executeQuery()) {

                assertTrue(rs.next());

                return rs.getBigDecimal("delivery_fee");
            }
        }
    }

    private void deleteTestOrder(int orderId)
            throws SQLException {

        String sql =
                "DELETE FROM orders WHERE id = ?";

        try (Connection con =
                     DatabaseConnection.getConnection();
             PreparedStatement ps =
                     con.prepareStatement(sql)) {

            ps.setInt(1, orderId);
            ps.executeUpdate();
        }
    }

    // ==========================================
    // Sprint 4 - Distance-Based Pricing
    // ==========================================

    @Test
    void testSaveOrderWithDeliveryPricing()
            throws SQLException {

        Order order = createValidOrder();

        String zone =
                findDeliveryZone(order.getRestaurantId());

        BigDecimal distance =
                new BigDecimal("3.00");

        BigDecimal deliveryFee =
                new BigDecimal("2.50");

        int orderId = 0;

        try {

            orderId = repository.saveOrder(
                    order,
                    zone,
                    ADDRESS,
                    distance,
                    deliveryFee
            );

            assertTrue(orderId > 0);

            BigDecimal expectedTotal =
                    BigDecimal.valueOf(order.getTotal())
                            .add(deliveryFee);

            assertEquals(
                    0,
                    expectedTotal.compareTo(
                            findSavedTotal(orderId)
                    )
            );

            assertEquals(
                    0,
                    deliveryFee.compareTo(
                            findSavedDeliveryFee(orderId)
                    )
            );

        } finally {

            if (orderId > 0) {
                deleteTestOrder(orderId);
            }
        }
    }

    // ==========================================
    // Sprint 4 - Dynamic Food Pricing
    // ==========================================

    @Test
    void testSaveOrderWithAdjustedFoodTotal()
            throws SQLException {

        Order order = createValidOrder();

        String zone =
                findDeliveryZone(order.getRestaurantId());

        BigDecimal distance =
                new BigDecimal("4.00");

        BigDecimal deliveryFee =
                new BigDecimal("3.00");

        BigDecimal adjustedFoodTotal =
                new BigDecimal("12.00");

        int orderId = 0;

        try {

            orderId = repository.saveOrder(
                    order,
                    zone,
                    ADDRESS,
                    distance,
                    deliveryFee,
                    adjustedFoodTotal
            );

            assertTrue(orderId > 0);

            BigDecimal expectedTotal =
                    adjustedFoodTotal.add(deliveryFee);

            assertEquals(
                    0,
                    expectedTotal.compareTo(
                            findSavedTotal(orderId)
                    )
            );

            assertEquals(
                    0,
                    deliveryFee.compareTo(
                            findSavedDeliveryFee(orderId)
                    )
            );

        } finally {

            if (orderId > 0) {
                deleteTestOrder(orderId);
            }
        }
    }

    // ==========================================
    // Invalid Delivery Pricing
    // ==========================================

    @Test
    void testNullDeliveryDistanceIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> repository.saveOrder(
                        createSimpleOrder(),
                        "Nablus",
                        ADDRESS,
                        null,
                        new BigDecimal("2.00")
                )
        );
    }

    @Test
    void testNegativeDeliveryDistanceIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> repository.saveOrder(
                        createSimpleOrder(),
                        "Nablus",
                        ADDRESS,
                        new BigDecimal("-1.00"),
                        new BigDecimal("2.00")
                )
        );
    }

    @Test
    void testNullDeliveryFeeIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> repository.saveOrder(
                        createSimpleOrder(),
                        "Nablus",
                        ADDRESS,
                        new BigDecimal("3.00"),
                        null
                )
        );
    }

    @Test
    void testNegativeDeliveryFeeIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> repository.saveOrder(
                        createSimpleOrder(),
                        "Nablus",
                        ADDRESS,
                        new BigDecimal("3.00"),
                        new BigDecimal("-2.00")
                )
        );
    }

    // ==========================================
    // Invalid Adjusted Food Total
    // ==========================================

    @Test
    void testNullAdjustedFoodTotalIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> repository.saveOrder(
                        createSimpleOrder(),
                        "Nablus",
                        ADDRESS,
                        new BigDecimal("3.00"),
                        new BigDecimal("2.00"),
                        null
                )
        );
    }

    @Test
    void testNegativeAdjustedFoodTotalIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> repository.saveOrder(
                        createSimpleOrder(),
                        "Nablus",
                        ADDRESS,
                        new BigDecimal("3.00"),
                        new BigDecimal("2.00"),
                        new BigDecimal("-5.00")
                )
        );
    }

    // ==========================================
    // Simple in-memory order for validation tests
    // ==========================================

    private Order createSimpleOrder() {

        MenuItem item = new MenuItem(
                1,
                1,
                "Test Pizza",
                5.00,
                true
        );

        return new Order(
                1,
                1,
                1,
                List.of(new OrderItem(item, 2))
        );
    }
}
