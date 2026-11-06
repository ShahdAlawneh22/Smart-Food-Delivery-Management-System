
package com.delivery.domain;

/**
 * Provides the menu item component of the Smart Food Delivery Management System.
 */
public class MenuItem {

    private final int id;
    private final int restaurantId;
    private final String name;
    private final double price;
    private final boolean available;

    /**
     * Creates a menu item instance.
     *
     * @param id the id value
     * @param name the name value
     * @param price the price value
     * @param available the available value
     */
    public MenuItem(int id, String name, double price, boolean available) {
        this(id, 0, name, price, available);
    }

    /**
     * Creates a menu item instance.
     *
     * @param id the id value
     * @param restaurantId the restaurant id value
     * @param name the name value
     * @param price the price value
     * @param available the available value
     */
    public MenuItem(int id, int restaurantId, String name,
                    double price, boolean available) {

        if (id <= 0) {
            throw new IllegalArgumentException("Menu item ID must be positive");
        }

        if (restaurantId < 0) {
            throw new IllegalArgumentException("Restaurant ID cannot be negative");
        }

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Menu item name cannot be empty");
        }

        if (!Double.isFinite(price) || price < 0) {
            throw new IllegalArgumentException(
                "Price must be a finite non-negative number"
            );
        }

        this.id = id;
        this.restaurantId = restaurantId;
        this.name = name;
        this.price = price;
        this.available = available;
    }

    /**
     * Returns the id.
     *
     * @return the result of this operation
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the restaurant id.
     *
     * @return the result of this operation
     */
    public int getRestaurantId() {
        return restaurantId;
    }

    /**
     * Returns the name.
     *
     * @return the result of this operation
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the price.
     *
     * @return the result of this operation
     */
    public double getPrice() {
        return price;
    }

    /**
     * Checks whether available.
     *
     * @return the result of this operation
     */
    public boolean isAvailable() {
        return available;
    }
}
