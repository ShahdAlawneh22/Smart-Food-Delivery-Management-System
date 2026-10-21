
package com.delivery.persistence;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.SQLException;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.delivery.domain.MenuItem;

class MenuRepositoryIntegrationTest {

    private final MenuRepository menuRepository = new MenuRepository();

    @Test
    void testAvailableItemsForRestaurant() throws SQLException {
        List<MenuItem> items = menuRepository.getAvailableMenuItems(1);

        assertFalse(items.isEmpty());

        for (MenuItem item : items) {
            assertEquals(1, item.getRestaurantId());
            assertTrue(item.isAvailable());
        }
    }

    @Test
    void testOnlyAvailableItemsAreReturned() throws SQLException {
        List<MenuItem> items = menuRepository.getAvailableMenuItems(2);

        for (MenuItem item : items) {
            assertTrue(item.isAvailable());
        }
    }

    @Test
    void testItemsBelongToSelectedRestaurant() throws SQLException {
        List<MenuItem> items = menuRepository.getAvailableMenuItems(3);

        for (MenuItem item : items) {
            assertEquals(3, item.getRestaurantId());
        }
    }

    @Test
    void testNonExistingRestaurantReturnsEmptyList() throws SQLException {
        List<MenuItem> items = menuRepository.getAvailableMenuItems(999999);

        assertTrue(items.isEmpty());
    }
}
