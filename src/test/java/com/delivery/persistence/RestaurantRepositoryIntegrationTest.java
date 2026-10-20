
package com.delivery.persistence;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.SQLException;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.delivery.domain.Restaurant;

class RestaurantRepositoryIntegrationTest {

    private final RestaurantRepository restaurantRepository =
            new RestaurantRepository();

    @Test
    void testOnlyOpenRestaurantsAreReturned() throws SQLException {

        List<Restaurant> restaurants =
                restaurantRepository.getAvailableRestaurants();

        assertEquals(2, restaurants.size());

        for (Restaurant restaurant : restaurants) {
            assertTrue(restaurant.isOpen());
        }
    }

    @Test
    void testClosedRestaurantIsNotReturned() throws SQLException {

        List<Restaurant> restaurants =
                restaurantRepository.getAvailableRestaurants();

        for (Restaurant restaurant : restaurants) {
            assertNotEquals("Burger House", restaurant.getName());
        }
    }

    @Test
    void testAvailableRestaurantNames() throws SQLException {

        List<Restaurant> restaurants =
                restaurantRepository.getAvailableRestaurants();

        assertEquals("Italian Restaurant", restaurants.get(0).getName());
        assertEquals("Pizza Place", restaurants.get(1).getName());
    }

    @Test
    void testAvailableRestaurantIds() throws SQLException {

        List<Restaurant> restaurants =
                restaurantRepository.getAvailableRestaurants();

        assertEquals(1, restaurants.get(0).getId());
        assertEquals(3, restaurants.get(1).getId());
    }
}
