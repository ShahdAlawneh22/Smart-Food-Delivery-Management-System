
package com.delivery.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.sql.SQLException;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.delivery.domain.Restaurant;
import com.delivery.persistence.RestaurantRepository;

class RestaurantServiceTest {

    private final RestaurantRepository restaurantRepository =
            mock(RestaurantRepository.class);

    private final RestaurantService restaurantService =
            new RestaurantService(restaurantRepository);

    @Test
    void testOnlyOpenRestaurantsAreReturned() throws SQLException {

        List<Restaurant> expected = List.of(
                new Restaurant(1, "Italian Restaurant", true),
                new Restaurant(3, "Pizza Place", true)
        );

        when(restaurantRepository.getAvailableRestaurants())
                .thenReturn(expected);

        List<Restaurant> restaurants =
                restaurantService.getAvailableRestaurants();

        assertEquals(2, restaurants.size());

        for (Restaurant restaurant : restaurants) {
            assertTrue(restaurant.isOpen());
        }
    }

    @Test
    void testClosedRestaurantIsNotReturned() throws SQLException {

        List<Restaurant> expected = List.of(
                new Restaurant(1, "Italian Restaurant", true),
                new Restaurant(3, "Pizza Place", true)
        );

        when(restaurantRepository.getAvailableRestaurants())
                .thenReturn(expected);

        List<Restaurant> restaurants =
                restaurantService.getAvailableRestaurants();

        for (Restaurant restaurant : restaurants) {
            assertNotEquals("Burger House", restaurant.getName());
        }
    }

    @Test
    void testAvailableRestaurantNames() throws SQLException {

        List<Restaurant> expected = List.of(
                new Restaurant(1, "Italian Restaurant", true),
                new Restaurant(3, "Pizza Place", true)
        );

        when(restaurantRepository.getAvailableRestaurants())
                .thenReturn(expected);

        List<Restaurant> restaurants =
                restaurantService.getAvailableRestaurants();

        assertEquals("Italian Restaurant", restaurants.get(0).getName());
        assertEquals("Pizza Place", restaurants.get(1).getName());
    }

    @Test
    void testDatabaseError() throws SQLException {

        when(restaurantRepository.getAvailableRestaurants())
                .thenThrow(new SQLException("Database unavailable"));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> restaurantService.getAvailableRestaurants()
        );

        assertInstanceOf(SQLException.class, exception.getCause());
    }
}
