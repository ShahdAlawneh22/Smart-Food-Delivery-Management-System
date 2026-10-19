
package com.delivery.service;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.delivery.domain.Restaurant;

class RestaurantServiceTest {

    private final RestaurantService restaurantService =
            new RestaurantService();

    @Test
    void testOnlyOpenRestaurantsAreReturned() {
        List<Restaurant> restaurants =
                restaurantService.getAvailableRestaurants();

        assertEquals(2, restaurants.size());

        for (Restaurant restaurant : restaurants) {
            assertTrue(restaurant.isOpen());
        }
    }

    @Test
    void testClosedRestaurantIsNotReturned() {
        List<Restaurant> restaurants =
                restaurantService.getAvailableRestaurants();

        for (Restaurant restaurant : restaurants) {
            assertNotEquals("Burger House", restaurant.getName());
        }
    }

    @Test
    void testAvailableRestaurantNames() {
        List<Restaurant> restaurants =
                restaurantService.getAvailableRestaurants();

        assertEquals("Italian Restaurant", restaurants.get(0).getName());
        assertEquals("Pizza Place", restaurants.get(1).getName());
    }
}
