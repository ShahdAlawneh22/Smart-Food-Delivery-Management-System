
package com.delivery.domain;

public class MenuItem {

    private final int id;
    private final int restaurantId;
    private final String name;
    private final double price;
    private final boolean available;

    public MenuItem(int id, String name, double price, boolean available) {
        this(id, 0, name, price, available);
    }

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

        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }

        this.id = id;
        this.restaurantId = restaurantId;
        this.name = name;
        this.price = price;
        this.available = available;
    }

    public int getId() {
        return id;
    }

    public int getRestaurantId() {
        return restaurantId;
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
