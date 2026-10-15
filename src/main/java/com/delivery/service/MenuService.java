
package com.delivery.service;

import java.util.ArrayList;
import java.util.List;

import com.delivery.domain.MenuItem;

/**
 * Provides menu-related services.
 */
public class MenuService {

    private final List<MenuItem> menuItems = new ArrayList<>();

    public MenuService() {
        menuItems.add(new MenuItem(1, "Burger", 3.50, true));
        menuItems.add(new MenuItem(2, "Pizza", 5.00, true));
        menuItems.add(new MenuItem(3, "Pasta", 4.25, false));
        menuItems.add(new MenuItem(4, "French Fries", 1.50, true));
    }

    public List<MenuItem> getAvailableMenuItems() {
        List<MenuItem> availableItems = new ArrayList<>();

        for (MenuItem item : menuItems) {
            if (item.isAvailable()) {
                availableItems.add(item);
            }
        }

        return availableItems;
    }
}
