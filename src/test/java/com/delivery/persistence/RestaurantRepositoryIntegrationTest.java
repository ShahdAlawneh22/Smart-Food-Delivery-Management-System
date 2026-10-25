
package com.delivery.persistence;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.delivery.domain.Restaurant;

class RestaurantRepositoryIntegrationTest {

    private final RestaurantRepository restaurantRepository =
            new RestaurantRepository();

    // Existing Sprint 1 tests

    @Test
    void testOnlyOpenRestaurantsAreReturned()
            throws SQLException {

        List<Restaurant> restaurants =
                restaurantRepository.getAvailableRestaurants();

        assertEquals(2, restaurants.size());

        for (Restaurant restaurant : restaurants) {
            assertTrue(restaurant.isOpen());
        }
    }

    @Test
    void testClosedRestaurantIsNotReturned()
            throws SQLException {

        List<Restaurant> restaurants =
                restaurantRepository.getAvailableRestaurants();

        for (Restaurant restaurant : restaurants) {
            assertNotEquals(
                    "Burger House",
                    restaurant.getName()
            );
        }
    }

    @Test
    void testAvailableRestaurantNames()
            throws SQLException {

        List<Restaurant> restaurants =
                restaurantRepository.getAvailableRestaurants();

        assertEquals(
                "Italian Restaurant",
                restaurants.get(0).getName()
        );
        assertEquals(
                "Pizza Place",
                restaurants.get(1).getName()
        );
    }

    @Test
    void testAvailableRestaurantIds()
            throws SQLException {

        List<Restaurant> restaurants =
                restaurantRepository.getAvailableRestaurants();

        assertEquals(1, restaurants.get(0).getId());
        assertEquals(3, restaurants.get(1).getId());
    }

    // New Sprint 2 - US2.3 delivery policy tests

    @Test
    void testItalianRestaurantDeliveryPolicy()
            throws SQLException {

        DeliveryPolicy policy =
                restaurantRepository.getDeliveryPolicy(1);

        assertNotNull(policy);
        assertEquals("Nablus", policy.getDeliveryZone());

        assertEquals(
                0,
                new BigDecimal("10.00").compareTo(
                        policy.getMinimumOrderValue()
                )
        );
    }

    @Test
    void testPizzaPlaceDeliveryPolicy()
            throws SQLException {

        DeliveryPolicy policy =
                restaurantRepository.getDeliveryPolicy(3);

        assertNotNull(policy);
        assertEquals("Nablus", policy.getDeliveryZone());

        assertEquals(
                0,
                new BigDecimal("10.00").compareTo(
                        policy.getMinimumOrderValue()
                )
        );
    }

    @Test
    void testClosedRestaurantPolicyIsNotReturned()
            throws SQLException {

        DeliveryPolicy policy =
                restaurantRepository.getDeliveryPolicy(2);

        assertNull(policy);
    }

    @Test
    void testInvalidRestaurantIdIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> restaurantRepository.getDeliveryPolicy(0)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> restaurantRepository.getDeliveryPolicy(-1)
        );
    }

    @Test
    void testNonExistingRestaurantPolicyReturnsNull()
            throws SQLException {

        DeliveryPolicy policy =
                restaurantRepository.getDeliveryPolicy(
                        Integer.MAX_VALUE
                );

        assertNull(policy);
    }
}
