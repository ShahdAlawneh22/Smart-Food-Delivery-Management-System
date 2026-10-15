
package com.delivery.domain;

/**
 * Represents a menu item in a restaurant.
 */
public class MenuItem {

    private final int id;
    private final String name;
    private final double price;
    private final boolean available;

    public MenuItem(int id, String name, double price, boolean available) {
        if (id <= 0) {
            throw new IllegalArgumentException("Menu item ID must be positive");
        }

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Menu item name cannot be empty");
        }

        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }

        this.id = id;
        this.name = name;
        this.price = price;
        this.available = available;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public boolean isAvailable() {
        return available;
    }
}
