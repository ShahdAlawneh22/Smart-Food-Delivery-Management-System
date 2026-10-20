
package com.delivery.service;

import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

import com.delivery.domain.Restaurant;
import com.delivery.persistence.RestaurantRepository;

/**
 * Provides restaurant-related services using PostgreSQL.
 */
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;

    public RestaurantService() {
        this(new RestaurantRepository());
    }

    public RestaurantService(RestaurantRepository restaurantRepository) {
        this.restaurantRepository =
                Objects.requireNonNull(restaurantRepository);
    }

    public List<Restaurant> getAvailableRestaurants() {

        try {
            return restaurantRepository.getAvailableRestaurants();
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to load restaurants from the database.", e);
        }
    }
}
