
package com.delivery.service;

import java.util.ArrayList;
import java.util.List;

import com.delivery.domain.Restaurant;

/**
 * Provides restaurant-related services.
 */
public class RestaurantService {

    private final List<Restaurant> restaurants = new ArrayList<>();

    public RestaurantService() {
        restaurants.add(new Restaurant(1, "Italian Restaurant", true));
        restaurants.add(new Restaurant(2, "Burger House", false));
        restaurants.add(new Restaurant(3, "Pizza Place", true));
    }

    public List<Restaurant> getAvailableRestaurants() {
        List<Restaurant> availableRestaurants = new ArrayList<>();

        for (Restaurant restaurant : restaurants) {
            if (restaurant.isOpen()) {
                availableRestaurants.add(restaurant);
            }
        }

        return availableRestaurants;
    }
}
