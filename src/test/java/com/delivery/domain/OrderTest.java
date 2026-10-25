
package com.delivery.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;

class OrderTest {

    private Order createValidOrder() {
        MenuItem pizza = new MenuItem(1, 1, "Pizza", 5.00, true);
        OrderItem item = new OrderItem(pizza, 2);

        return new Order(1, 1, 1, List.of(item));
    }

    @Test
    void testNewOrderStatusIsPending() {
        MenuItem pizza = new MenuItem(1, 1, "Pizza", 5.00, true);
        OrderItem orderItem = new OrderItem(pizza, 2);

        Order order = new Order(1, 1, 1, List.of(orderItem));

        assertEquals(OrderStatus.PENDING, order.getStatus());
    }

    @Test
    void testOrderTotalCalculation() {
        MenuItem pizza = new MenuItem(1, 1, "Pizza", 5.00, true);
        MenuItem pasta = new MenuItem(2, 1, "Pasta", 4.25, true);

        OrderItem pizzaOrder = new OrderItem(pizza, 2);
        OrderItem pastaOrder = new OrderItem(pasta, 3);

        Order order = new Order(
                1, 1, 1, List.of(pizzaOrder, pastaOrder)
        );

        assertEquals(22.75, order.getTotal(), 0.001);
    }

    @Test
    void testEmptyOrderIsRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Order(1, 1, 1, List.of())
        );
    }

    @Test
    void testWrongRestaurantItemIsRejected() {
        MenuItem pizza = new MenuItem(1, 2, "Pizza", 5.00, true);
        OrderItem orderItem = new OrderItem(pizza, 1);

        assertThrows(
                IllegalArgumentException.class,
                () -> new Order(1, 1, 1, List.of(orderItem))
        );
    }

    @Test
    void testInvalidQuantityIsRejected() {
        MenuItem pizza = new MenuItem(1, 1, "Pizza", 5.00, true);

        assertThrows(
                IllegalArgumentException.class,
                () -> new OrderItem(pizza, 0)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new OrderItem(pizza, -2)
        );
    }

    @Test
    void testUnavailableItemIsRejected() {
        MenuItem pasta = new MenuItem(2, 1, "Pasta", 4.25, false);

        assertThrows(
                IllegalArgumentException.class,
                () -> new OrderItem(pasta, 1)
        );
    }

    @Test
    void testPendingOrderCanBeCancelled() {
        Order order = createValidOrder();

        assertTrue(order.canCancel());
        assertEquals(OrderStatus.PENDING, order.getStatus());
    }

    @Test
    void testCancelChangesStatusToCancelled() {
        Order order = createValidOrder();

        order.cancel();

        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        assertFalse(order.canCancel());
    }

    @Test
    void testCancellingAlreadyCancelledOrderIsRejected() {
        Order order = createValidOrder();

        order.cancel();

        assertThrows(
                IllegalStateException.class,
                () -> order.cancel()
        );

        assertEquals(OrderStatus.CANCELLED, order.getStatus());
    }
}
