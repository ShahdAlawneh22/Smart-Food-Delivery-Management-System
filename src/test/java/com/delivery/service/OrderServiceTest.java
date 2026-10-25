
package com.delivery.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.sql.SQLException;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.delivery.domain.MenuItem;
import com.delivery.domain.Order;
import com.delivery.domain.OrderItem;
import com.delivery.persistence.OrderRepository;

class OrderServiceTest {

    private final OrderRepository repository =
            mock(OrderRepository.class);

    private final OrderService service =
            new OrderService(repository);

    private Order createValidOrder() {
        MenuItem menuItem = new MenuItem(
                1, 1, "Pizza", 5.00, true
        );

        OrderItem item = new OrderItem(menuItem, 2);

        return new Order(
                1, 1, 1, List.of(item)
        );
    }

    @Test
    void testCreateOrderSuccessfully() throws SQLException {
        Order order = createValidOrder();

        when(repository.saveOrder(order)).thenReturn(10);

        int orderId = service.createOrder(order);

        assertEquals(10, orderId);
        verify(repository).saveOrder(order);
    }

    @Test
    void testNullOrderIsRejected() throws SQLException {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.createOrder(null)
        );

        verify(repository, never()).saveOrder(any());
    }

    @Test
    void testEmptyOrderIsRejected() throws SQLException {
        Order emptyOrder = mock(Order.class);

        when(emptyOrder.getItems()).thenReturn(List.of());

        assertThrows(
                IllegalArgumentException.class,
                () -> service.createOrder(emptyOrder)
        );

        verify(repository, never()).saveOrder(any());
    }

    @Test
    void testDatabaseFailureIsHandled() throws SQLException {
        Order order = createValidOrder();

        when(repository.saveOrder(order))
                .thenThrow(new SQLException("Database error"));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> service.createOrder(order)
        );

        assertInstanceOf(
                SQLException.class,
                exception.getCause()
        );

        verify(repository).saveOrder(order);
    }

    @Test
    void testNullRepositoryIsRejected() {
        assertThrows(
                NullPointerException.class,
                () -> new OrderService(null)
        );
    }

    // Existing cancellation tests

    @Test
    void testCancelOrderSuccessfully() throws SQLException {
        int orderId = 10;

        when(repository.cancelOrder(orderId)).thenReturn(true);

        boolean result = service.cancelOrder(orderId);

        assertTrue(result);
        verify(repository).cancelOrder(orderId);
    }

    @Test
    void testCancelOrderReturnsFalse() throws SQLException {
        int orderId = 20;

        when(repository.cancelOrder(orderId)).thenReturn(false);

        boolean result = service.cancelOrder(orderId);

        assertFalse(result);
        verify(repository).cancelOrder(orderId);
    }

    @Test
    void testInvalidOrderIdIsRejected() throws SQLException {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.cancelOrder(0)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.cancelOrder(-1)
        );

        verify(repository, never()).cancelOrder(anyInt());
    }

    @Test
    void testCancelOrderDatabaseFailureIsHandled()
            throws SQLException {

        int orderId = 30;

        when(repository.cancelOrder(orderId))
                .thenThrow(new SQLException("Database error"));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> service.cancelOrder(orderId)
        );

        assertInstanceOf(
                SQLException.class,
                exception.getCause()
        );

        verify(repository).cancelOrder(orderId);
    }

    // New tests: customer-specific order cancellation

    @Test
    void testCustomerCanCancelOwnPendingOrder()
            throws SQLException {

        int orderId = 40;
        int customerId = 1;

        when(repository.cancelOrder(orderId, customerId))
                .thenReturn(true);

        boolean result =
                service.cancelOrder(orderId, customerId);

        assertTrue(result);

        verify(repository).cancelOrder(orderId, customerId);
        verify(repository, never()).cancelOrder(anyInt());
    }

    @Test
    void testCustomerCancellationReturnsFalse()
            throws SQLException {

        int orderId = 41;
        int customerId = 2;

        when(repository.cancelOrder(orderId, customerId))
                .thenReturn(false);

        boolean result =
                service.cancelOrder(orderId, customerId);

        assertFalse(result);
        verify(repository).cancelOrder(orderId, customerId);
    }

    @Test
    void testInvalidOrderIdForCustomerIsRejected()
            throws SQLException {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.cancelOrder(0, 1)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.cancelOrder(-1, 1)
        );

        verify(repository, never())
                .cancelOrder(anyInt(), anyInt());
    }

    @Test
    void testInvalidCustomerIdIsRejected()
            throws SQLException {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.cancelOrder(10, 0)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.cancelOrder(10, -1)
        );

        verify(repository, never())
                .cancelOrder(anyInt(), anyInt());
    }

    @Test
    void testCustomerCancellationDatabaseFailureIsHandled()
            throws SQLException {

        int orderId = 42;
        int customerId = 1;

        when(repository.cancelOrder(orderId, customerId))
                .thenThrow(new SQLException("Database error"));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> service.cancelOrder(orderId, customerId)
        );

        assertInstanceOf(
                SQLException.class,
                exception.getCause()
        );

        verify(repository).cancelOrder(orderId, customerId);
    }
}
