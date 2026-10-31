package com.delivery.domain;


/**
 * Provides the restaurant component of the Smart Food Delivery Management System.
 */
public class Restaurant {

    private final int id;
    private final String name;
    private final boolean open;

    /**
     * Creates a restaurant instance.
     *
     * @param id the id value
     * @param name the name value
     * @param open the open value
     */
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

    /**
     * Returns the id.
     *
     * @return the result of this operation
     */
    public int getId() {
        return id;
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
     * Checks whether open.
     *
     * @return the result of this operation
     */
    public boolean isOpen() {
        return open;
    }
}
