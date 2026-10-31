
package com.delivery.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.delivery.domain.Restaurant;

/**
 * Provides the restaurant repository component of the Smart Food Delivery Management System.
    
 */
public class RestaurantRepository {

    /**
     * Creates a RestaurantRepository instance.
     
     */
    public RestaurantRepository() {
    }


    // Sprint 1 - Get available restaurants
    /**
     * Returns the available restaurants.
     *
     * @return the result of this operation
     * @throws SQLException if a database operation fails
     */
    public List<Restaurant> getAvailableRestaurants()
            throws SQLException {

        List<Restaurant> restaurants = new ArrayList<>();

        String sql = """
                SELECT id, name, is_open
                FROM restaurants
                WHERE is_open = TRUE
                ORDER BY id
                """;

        try (Connection connection =
                    DatabaseConnection.getConnection();
             PreparedStatement statement =
                    connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                Restaurant restaurant = new Restaurant(
                        result.getInt("id"),
                        result.getString("name"),
                        result.getBoolean("is_open")
                );

                restaurants.add(restaurant);
            }
        }

        return restaurants;
    }

    // Sprint 2 - US2.3: Get delivery policy
    /**
     * Returns the delivery policy.
     *
     * @param restaurantId the restaurant id value
     * @return the result of this operation
     * @throws SQLException if a database operation fails
     */
    public DeliveryPolicy getDeliveryPolicy(int restaurantId)
            throws SQLException {

        if (restaurantId <= 0) {
            throw new IllegalArgumentException(
                    "Restaurant ID must be positive"
            );
        }

        String sql = """
                SELECT delivery_zone, minimum_order_value
                FROM restaurants
                WHERE id = ? AND is_open = TRUE
                """;

        try (Connection connection =
                    DatabaseConnection.getConnection();
             PreparedStatement statement =
                    connection.prepareStatement(sql)) {

            statement.setInt(1, restaurantId);

            try (ResultSet result = statement.executeQuery()) {

                if (!result.next()) {
                    return null;
                }

                return new DeliveryPolicy(
                        result.getString("delivery_zone"),
                        result.getBigDecimal("minimum_order_value")
                );
            }
        }
    }
}
