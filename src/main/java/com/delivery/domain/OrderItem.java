
package com.delivery.domain;

/**
 * Provides the order item component of the Smart Food Delivery Management System.
 */
public class OrderItem {

    private final MenuItem menuItem;
    private final int quantity;

    /**
     * Creates a order item instance.
     *
     * @param menuItem the menu item value
     * @param quantity the quantity value
     */
    public OrderItem(MenuItem menuItem, int quantity) {

        if (menuItem == null) {
            throw new IllegalArgumentException(
                    "Menu item cannot be null"
            );
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero"
            );
        }

        if (!menuItem.isAvailable()) {
            throw new IllegalArgumentException(
                    "Cannot order an unavailable menu item"
            );
        }

        this.menuItem = menuItem;
        this.quantity = quantity;
    }

    /**
     * Returns the menu item.
     *
     * @return the result of this operation
     */
    public MenuItem getMenuItem() {
        return menuItem;
    }

    /**
     * Returns the quantity.
     *
     * @return the result of this operation
     */
    public int getQuantity() {
        return quantity;
    }

    /**
     * Returns the subtotal.
     *
     * @return the result of this operation
     */
    public double getSubtotal() {
        return menuItem.getPrice() * quantity;
    }
}
