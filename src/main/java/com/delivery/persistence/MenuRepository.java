
package com.delivery.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.delivery.domain.MenuItem;

/**
 * Provides the menu repository component of the Smart Food Delivery Management System.
    
 */
public class MenuRepository {

    /**
     * Creates a MenuRepository instance.
     
     */
    public MenuRepository() {
    }


    /**
     * Returns the available menu items.
     *
     * @param restaurantId the restaurant id value
     * @return the result of this operation
     * @throws SQLException if a database operation fails
     */
    public List<MenuItem> getAvailableMenuItems(int restaurantId) throws SQLException {

        List<MenuItem> menuItems = new ArrayList<>();

        String sql = "SELECT id, restaurant_id, name, price, is_available "
                + "FROM menu_items "
                + "WHERE restaurant_id = ? AND is_available = TRUE "
                + "ORDER BY id";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, restaurantId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {
                    MenuItem item = new MenuItem(
                            resultSet.getInt("id"),
                            resultSet.getInt("restaurant_id"),
                            resultSet.getString("name"),
                            resultSet.getDouble("price"),
                            resultSet.getBoolean("is_available")
                    );

                    menuItems.add(item);
                }
            }
        }

        return menuItems;
    }
}
