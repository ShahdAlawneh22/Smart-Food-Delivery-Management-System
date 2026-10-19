package com.delivery.service;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.delivery.domain.MenuItem;

class MenuServiceTest {

    private final MenuService menuService = new MenuService();

    @Test
    void testOnlyAvailableMenuItemsAreReturned() {
        List<MenuItem> items = menuService.getAvailableMenuItems();

        assertEquals(3, items.size());

        for (MenuItem item : items) {
            assertTrue(item.isAvailable());
        }
    }

    @Test
    void testUnavailableItemIsNotReturned() {
        List<MenuItem> items = menuService.getAvailableMenuItems();

        for (MenuItem item : items) {
            assertNotEquals("Pasta", item.getName());
        }
    }

    @Test
    void testMenuItemPrices() {
        List<MenuItem> items = menuService.getAvailableMenuItems();

        assertEquals(3.50, items.get(0).getPrice(), 0.001);
        assertEquals(5.00, items.get(1).getPrice(), 0.001);
        assertEquals(1.50, items.get(2).getPrice(), 0.001);
    }
}
