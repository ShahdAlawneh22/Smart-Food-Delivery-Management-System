
package com.delivery.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.delivery.domain.Restaurant;

public class RestaurantRepository {

    public List<Restaurant> getAvailableRestaurants() throws SQLException {

        List<Restaurant> restaurants = new ArrayList<>();

        String sql = """
                SELECT id, name, is_open
                FROM restaurants
                WHERE is_open = TRUE
                ORDER BY id
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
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
}
