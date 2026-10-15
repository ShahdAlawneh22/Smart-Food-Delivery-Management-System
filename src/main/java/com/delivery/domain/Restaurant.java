package com.delivery.domain;

/**
 * Represents a restaurant in the food delivery system.
 */
public class Restaurant {

    private final int id;
    private final String name;
    private final boolean open;

    public Restaurant(int id, String name, boolean open) {
        if (id <= 0) {
            throw new IllegalArgumentException("Restaurant ID must be positive");
        }

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Restaurant name cannot be empty");
        }

        this.id = id;
        this.name = name;
        this.open = open;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public boolean isOpen() {
        return open;
    }
}
