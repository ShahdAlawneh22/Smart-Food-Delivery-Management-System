package com.delivery.persistence;

import java.math.BigDecimal;

import java.math.RoundingMode;

import java.sql.Connection;

import java.sql.PreparedStatement;

import java.sql.ResultSet;

import java.sql.SQLException;

import java.sql.Statement;

import java.sql.Timestamp;

import java.sql.Types;

import com.delivery.domain.DeliveryRequirements;

import com.delivery.domain.Order;

import com.delivery.domain.OrderType;

import com.delivery.domain.OrderItem;

import com.delivery.domain.OrderStatus;

/**

 * Handles persistence operations for customer orders,

 * including delivery costs, dynamic pricing, driver

 * assignments, cancellation, and status transitions.

 */

public class OrderRepository {

    /**

     * Creates an order repository.

     */

    public OrderRepository() {

    }

    /**

     * Saves an order using the original Sprint 2 method.

     *

     * @param order the order to save

     * @param deliveryZone the delivery zone

     * @param deliveryAddress the delivery address

     * @return generated order ID

     * @throws SQLException if saving fails

     */

    public int saveOrder(

            Order order,

            String deliveryZone,

            String deliveryAddress) throws SQLException {

        validateOrderInformation(

                order, deliveryZone, deliveryAddress);

        return insertOrder(

                order,

                deliveryZone.trim(),

                deliveryAddress.trim(),

                null,

                null);

    }

    /**

     * Saves an order with distance-based delivery pricing.

     *

     * @param order the order to save

     * @param deliveryZone the delivery zone

     * @param deliveryAddress the delivery address

     * @param distanceKm delivery distance in kilometers

     * @param deliveryFee calculated delivery fee

     * @return generated order ID

     * @throws SQLException if saving fails

     */

    public int saveOrder(

            Order order,

            String deliveryZone,

            String deliveryAddress,

            BigDecimal distanceKm,

            BigDecimal deliveryFee) throws SQLException {

        validateOrderInformation(

                order, deliveryZone, deliveryAddress);

        validateDeliveryPricing(distanceKm, deliveryFee);

        return insertOrder(

                order,

                deliveryZone.trim(),

                deliveryAddress.trim(),

                distanceKm,

                deliveryFee);

    }

    /**

     * Saves an order with dynamically adjusted food pricing

     * and distance-based delivery fees.

     *

     * @param order the order to save

     * @param deliveryZone the delivery zone

     * @param deliveryAddress the delivery address

     * @param distanceKm the delivery distance in kilometers

     * @param deliveryFee the calculated delivery fee

     * @param adjustedFoodTotal food subtotal after the

     *        selected pricing strategy

     * @return generated order ID

     * @throws SQLException if database access fails

     * @throws IllegalArgumentException if pricing is invalid

     */

    public int saveOrder(

            Order order,

            String deliveryZone,

            String deliveryAddress,

            BigDecimal distanceKm,

            BigDecimal deliveryFee,

            BigDecimal adjustedFoodTotal) throws SQLException {

        validateOrderInformation(

                order, deliveryZone, deliveryAddress);

        validateDeliveryPricing(distanceKm, deliveryFee);

        if (adjustedFoodTotal == null

                || adjustedFoodTotal.signum() < 0) {

            throw new IllegalArgumentException(

                    "Adjusted food total must be non-negative");

        }

        return insertOrder(

                order,

                deliveryZone.trim(),

                deliveryAddress.trim(),

                distanceKm,

                deliveryFee,

                adjustedFoodTotal);

    }

    /**

     * Validates information required to save an order.

     *

     * @param order the order

     * @param deliveryZone the delivery zone

     * @param deliveryAddress the delivery address

     */

    private void validateOrderInformation(

            Order order,

            String deliveryZone,

            String deliveryAddress) {

        if (order == null) {

            throw new IllegalArgumentException(

                    "Order cannot be null");

        }

        if (deliveryZone == null

                || deliveryZone.trim().isEmpty()) {

            throw new IllegalArgumentException(

                    "Delivery zone cannot be empty");

        }

        if (deliveryAddress == null

                || deliveryAddress.trim().isEmpty()) {

            throw new IllegalArgumentException(

                    "Delivery address cannot be empty");

        }

        if (order.getOrderType() == null

                || order.getExpressFee() == null

                || order.getExpressFee().signum() < 0) {

            throw new IllegalArgumentException(

                    "Order type and express fee must be valid");

        }

        if (order.getOrderType() == OrderType.EXPRESS

                && order.getExpressFee().signum() <= 0) {

            throw new IllegalArgumentException(

                    "Express orders must have a positive express fee");

        }

        if (order.getOrderType() != OrderType.EXPRESS

                && order.getExpressFee().signum() != 0) {

            throw new IllegalArgumentException(

                    "Only express orders may have an express fee");

        }

        if ((order.getOrderType() == OrderType.SCHEDULED)

                != (order.getScheduledDeliveryTime() != null)) {

            throw new IllegalArgumentException(

                    "Scheduled orders require a delivery time, "

                    + "and other orders cannot have one");

        }

    }

    /**

     * Validates distance and delivery fee amounts.

     *

     * @param distanceKm delivery distance

     * @param deliveryFee delivery charge

     */

    private void validateDeliveryPricing(

            BigDecimal distanceKm,

            BigDecimal deliveryFee) {

        if (distanceKm == null

                || distanceKm.signum() < 0) {

            throw new IllegalArgumentException(

                    "Delivery distance cannot be negative or null");

        }

        if (deliveryFee == null

                || deliveryFee.signum() < 0) {

            throw new IllegalArgumentException(

                    "Delivery fee cannot be negative or null");

        }

    }

    /**

     * Inserts an order using legacy pricing.

     *

     * @param order the order

     * @param deliveryZone the delivery zone

     * @param deliveryAddress the delivery address

     * @param distanceKm optional delivery distance

     * @param deliveryFee optional delivery fee

     * @return generated order ID

     * @throws SQLException if saving fails

     */

    private int insertOrder(

            Order order,

            String deliveryZone,

            String deliveryAddress,

            BigDecimal distanceKm,

            BigDecimal deliveryFee) throws SQLException {

        return insertOrder(

                order,

                deliveryZone,

                deliveryAddress,

                distanceKm,

                deliveryFee,

                null);

    }

    /**

     * Inserts an order and its items in one database transaction.

     *

     * @param order the order

     * @param deliveryZone the delivery zone

     * @param deliveryAddress the delivery address

     * @param distanceKm optional delivery distance

     * @param deliveryFee optional delivery fee

     * @param adjustedFoodTotal optional adjusted food subtotal

     * @return generated order ID

     * @throws SQLException if saving fails

     */

    private int insertOrder(Order order, String deliveryZone,
            String deliveryAddress, BigDecimal distanceKm,
            BigDecimal deliveryFee, BigDecimal adjustedFoodTotal)
            throws SQLException {

        boolean hasDeliveryPricing = distanceKm != null && deliveryFee != null;
        String orderSql = buildOrderInsertSql(hasDeliveryPricing);
        BigDecimal finalTotal = calculateFinalTotal(
                order, deliveryFee, adjustedFoodTotal, hasDeliveryPricing);

        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                verifyMenuItemsAvailable(connection, order);
                int orderId = insertOrderRow(connection, orderSql, order,
                        deliveryZone, deliveryAddress, distanceKm,
                        deliveryFee, finalTotal, hasDeliveryPricing);
                insertOrderItems(connection, order, orderId);
                connection.commit();
                return orderId;
            } catch (SQLException | RuntimeException e) {
                rollbackWithSuppressed(connection, e);
                throw e;
            }
        }
    }

    /** Builds the SQL statement for legacy or distance-based orders. */
    private String buildOrderInsertSql(boolean hasDeliveryPricing) {
        if (hasDeliveryPricing) {
            return "INSERT INTO orders "
                    + "(customer_id, restaurant_id, status, total_amount, "
                    + "delivery_zone, delivery_address, delivery_distance_km, "
                    + "delivery_fee, order_type, express_fee, scheduled_delivery_time) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        }
        return "INSERT INTO orders "
                + "(customer_id, restaurant_id, status, total_amount, "
                + "delivery_zone, delivery_address, order_type, express_fee, "
                + "scheduled_delivery_time) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
    }

    /** Calculates the food, delivery and express total in the original order. */
    private BigDecimal calculateFinalTotal(Order order, BigDecimal deliveryFee,
            BigDecimal adjustedFoodTotal, boolean hasDeliveryPricing) {
        BigDecimal foodTotal = BigDecimal.valueOf(order.getTotal())
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = adjustedFoodTotal == null
                ? foodTotal
                : adjustedFoodTotal.setScale(2, RoundingMode.HALF_UP);
        if (hasDeliveryPricing) {
            total = total.add(deliveryFee);
        }
        return total.add(order.getExpressFee())
                .setScale(2, RoundingMode.HALF_UP);
    }

    /** Locks and validates all menu items before the order is inserted. */
    private void verifyMenuItemsAvailable(Connection connection, Order order)
            throws SQLException {
        String sql = "SELECT 1 FROM menu_items WHERE id = ? "
                + "AND restaurant_id = ? AND is_available = TRUE FOR SHARE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (OrderItem item : order.getItems()) {
                statement.setInt(1, item.getMenuItem().getId());
                statement.setInt(2, order.getRestaurantId());
                try (ResultSet result = statement.executeQuery()) {
                    if (!result.next()) {
                        throw new SQLException("Menu item is unavailable or "
                                + "does not belong to this restaurant: "
                                + item.getMenuItem().getId());
                    }
                }
            }
        }
    }

    /** Inserts the order header and returns its database-generated ID. */
    private int insertOrderRow(Connection connection, String sql, Order order,
            String deliveryZone, String deliveryAddress, BigDecimal distanceKm,
            BigDecimal deliveryFee, BigDecimal finalTotal,
            boolean hasDeliveryPricing) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, order.getCustomerId());
            statement.setInt(2, order.getRestaurantId());
            statement.setString(3, order.getStatus().name());
            statement.setBigDecimal(4, finalTotal);
            statement.setString(5, deliveryZone);
            statement.setString(6, deliveryAddress);
            int typeIndex = 7;
            if (hasDeliveryPricing) {
                statement.setBigDecimal(7, distanceKm);
                statement.setBigDecimal(8, deliveryFee);
                typeIndex = 9;
            }
            bindOrderTypeFields(statement, order, typeIndex);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("Failed to generate order ID");
                }
                return keys.getInt(1);
            }
        }
    }

    /** Binds the type, express fee and optional scheduled delivery time. */
    private void bindOrderTypeFields(PreparedStatement statement, Order order,
            int typeIndex) throws SQLException {
        statement.setString(typeIndex, order.getOrderType().name());
        statement.setBigDecimal(typeIndex + 1, order.getExpressFee());
        if (order.getScheduledDeliveryTime() == null) {
            statement.setNull(typeIndex + 2, Types.TIMESTAMP);
        } else {
            statement.setTimestamp(typeIndex + 2,
                    Timestamp.valueOf(order.getScheduledDeliveryTime()));
        }
    }

    /** Inserts all order lines as a JDBC batch in the same transaction. */
    private void insertOrderItems(Connection connection, Order order, int orderId)
            throws SQLException {
        String sql = "INSERT INTO order_items "
                + "(order_id, menu_item_id, quantity, unit_price) "
                + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (OrderItem item : order.getItems()) {
                statement.setInt(1, orderId);
                statement.setInt(2, item.getMenuItem().getId());
                statement.setInt(3, item.getQuantity());
                statement.setDouble(4, item.getMenuItem().getPrice());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    /** Attempts rollback without hiding the original SQL/runtime failure. */
    private void rollbackWithSuppressed(Connection connection, Exception cause) {
        try {
            connection.rollback();
        } catch (SQLException rollbackError) {
            cause.addSuppressed(rollbackError);
        }
    }

    /**

     * Cancels only the customer's own pending order.

     *

     * @param orderId the order ID

     * @param customerId the customer ID

     * @return true when cancellation succeeds

     * @throws SQLException if database access fails

     */

    public boolean cancelOrder(

            int orderId,

            int customerId) throws SQLException {

        if (orderId <= 0) {

            throw new IllegalArgumentException(

                    "Order ID must be positive");

        }

        if (customerId <= 0) {

            throw new IllegalArgumentException(

                    "Customer ID must be positive");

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

    /**

     * Assigns an available driver to an eligible order.

     *

     * @param orderId the order ID

     * @param driverId the driver ID

     * @return true when the driver is assigned

     * @throws SQLException if database access fails

     */

    public boolean assignDriver(

            int orderId,

            int driverId) throws SQLException {

        if (orderId <= 0 || driverId <= 0) {

            throw new IllegalArgumentException(

                    "Order ID and Driver ID must be positive");

        }

        String lockOrderSql =

                "SELECT id FROM orders "

                + "WHERE id = ? "

                + "AND driver_id IS NULL "

                + "AND status IN "

                + "('PENDING', 'CONFIRMED', 'PREPARING', 'READY') "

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

                try (PreparedStatement statement =

                        connection.prepareStatement(lockOrderSql)) {

                    statement.setInt(1, orderId);

                    try (ResultSet result =

                            statement.executeQuery()) {

                        if (!result.next()) {

                            connection.rollback();

                            return false;

                        }

                    }

                }

                try (PreparedStatement statement =

                        connection.prepareStatement(updateDriverSql)) {

                    statement.setInt(1, driverId);

                    if (statement.executeUpdate() != 1) {

                        connection.rollback();

                        return false;

                    }

                }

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

                rollbackWithSuppressed(connection, e);

                throw e;

            }

        }

    }

    /**

     * Updates an order status using valid transitions.

     *

     * @param orderId the order ID

     * @param customerId the customer ID

     * @param newStatus the requested status

     * @return true when the status changes

     * @throws SQLException if database access fails

     */

    public boolean updateOrderStatus(

            int orderId,

            int customerId,

            OrderStatus newStatus) throws SQLException {

        if (orderId <= 0 || customerId <= 0) {

            throw new IllegalArgumentException(

                    "Order ID and Customer ID must be positive");

        }

        if (newStatus == null) {

            throw new IllegalArgumentException(

                    "New status cannot be null");

        }

        String selectSql =

                "SELECT status, driver_id FROM orders "

                + "WHERE id = ? AND customer_id = ? FOR UPDATE";

        String updateOrderSql =

                "UPDATE orders SET status = ? "

                + "WHERE id = ? AND customer_id = ?";

        String releaseDriverSql =

                "UPDATE drivers SET status = 'AVAILABLE' "

                + "WHERE id = ? AND status = 'BUSY'";

        try (Connection connection =

                DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                OrderStatus currentStatus;

                Integer driverId;

                try (PreparedStatement ps =

                        connection.prepareStatement(selectSql)) {

                    ps.setInt(1, orderId);

                    ps.setInt(2, customerId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {

                            connection.rollback();

                            return false;

                        }

                        currentStatus = OrderStatus.valueOf(

                                rs.getString("status"));

                        driverId = (Integer) rs.getObject(

                                "driver_id");

                    }

                }

                boolean validTransition =

                        switch (currentStatus) {

                            case PENDING ->

                                newStatus == OrderStatus.CONFIRMED;

                            case CONFIRMED ->

                                newStatus == OrderStatus.PREPARING;

                            case PREPARING ->

                                newStatus == OrderStatus.READY;

                            case READY ->

                                newStatus == OrderStatus.OUT_FOR_DELIVERY

                                && driverId != null;

                            case OUT_FOR_DELIVERY ->

                                newStatus == OrderStatus.DELIVERED;

                            case DELIVERED, CANCELLED -> false;

                        };

                if (!validTransition) {

                    connection.rollback();

                    return false;

                }

                try (PreparedStatement ps =

                        connection.prepareStatement(updateOrderSql)) {

                    ps.setString(1, newStatus.name());

                    ps.setInt(2, orderId);

                    ps.setInt(3, customerId);

                    if (ps.executeUpdate() != 1) {

                        connection.rollback();

                        return false;

                    }

                }

                if (newStatus == OrderStatus.DELIVERED

                        && driverId != null) {

                    try (PreparedStatement ps =

                            connection.prepareStatement(

                                    releaseDriverSql)) {

                        ps.setInt(1, driverId);

                        if (ps.executeUpdate() != 1) {

                            connection.rollback();

                            return false;

                        }

                    }

                }

                connection.commit();

                return true;

            } catch (SQLException | RuntimeException e) {

                rollbackWithSuppressed(connection, e);

                throw e;

            }

        }

    }

    /**

     * Finds the distance and item count needed to select an eligible driver.

     *

     * @param orderId order identifier

     * @return delivery requirements, or null when the order does not exist

     * @throws SQLException if database access fails

     */

    public DeliveryRequirements findDeliveryRequirements(int orderId)

            throws SQLException {

        if (orderId <= 0) {

            throw new IllegalArgumentException("Order ID must be positive");

        }

        String sql = """

                SELECT COALESCE(o.delivery_distance_km, 0) AS distance_km,

                       COALESCE(SUM(oi.quantity), 0) AS item_count

                FROM orders o

                LEFT JOIN order_items oi ON oi.order_id = o.id

                WHERE o.id = ?

                GROUP BY o.id, o.delivery_distance_km

                """;

        try (Connection connection = DatabaseConnection.getConnection();

             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, orderId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    return new DeliveryRequirements(

                            result.getBigDecimal("distance_km"),

                            result.getInt("item_count"));

                }

            }

        }

        return null;

    }

    /**

     * Finds the customer who owns an order.

     *

     * @param orderId the order ID

     * @return customer ID or zero when not found

     * @throws SQLException if database access fails

     */

    public int findCustomerIdByOrderId(int orderId)

            throws SQLException {

        if (orderId <= 0) {

            throw new IllegalArgumentException(

                    "Order ID must be positive");

        }

        String sql =

                "SELECT customer_id FROM orders WHERE id = ?";

        try (Connection connection =

                     DatabaseConnection.getConnection();

             PreparedStatement statement =

                     connection.prepareStatement(sql)) {

            statement.setInt(1, orderId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    return result.getInt("customer_id");

                }

            }

        }

        return 0;

    }

}
