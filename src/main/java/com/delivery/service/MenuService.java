
package com.delivery.service;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.delivery.domain.MenuItem;
import com.delivery.persistence.MenuRepository;

public class MenuService {

    private final MenuRepository menuRepository;

    public MenuService() {
        this(new MenuRepository());
    }

    public MenuService(MenuRepository menuRepository) {
        this.menuRepository = Objects.requireNonNull(menuRepository);
    }

    public List<MenuItem> getAvailableMenuItems(int restaurantId) {
        if (restaurantId <= 0) {
            throw new IllegalArgumentException("Restaurant ID must be positive");
        }

        try {
            return menuRepository.getAvailableMenuItems(restaurantId);
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to load menu items from the database.", e
            );
        }
    }

    @Deprecated
    public List<MenuItem> getAvailableMenuItems() {
        List<MenuItem> items = new ArrayList<>();

        items.add(new MenuItem(1, "Burger", 3.50, true));
        items.add(new MenuItem(2, "Pizza", 5.00, true));
        items.add(new MenuItem(3, "Pasta", 4.25, false));
        items.add(new MenuItem(4, "French Fries", 1.50, true));

        items.removeIf(item -> !item.isAvailable());

        return items;
    }
}
