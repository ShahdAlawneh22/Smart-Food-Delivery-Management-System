
package com.delivery.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.delivery.domain.MenuItem;
import com.delivery.domain.Order;
import com.delivery.domain.OrderItem;
import com.delivery.persistence.DeliveryPolicy;
import com.delivery.persistence.OrderRepository;
import com.delivery.persistence.RestaurantRepository;

class OrderServiceTest {

    private final OrderRepository repository =
            mock(OrderRepository.class);

    private final OrderService service =
            new OrderService(repository);

    // Helper: Create a valid order
    private Order createValidOrder() {

        MenuItem menuItem = new MenuItem(
                1, 1, "Pizza", 5.00, true
        );

        OrderItem item = new OrderItem(menuItem, 2);

        return new Order(
                1, 1, 1, List.of(item)
        );
    }

    // Helper: Create a valid delivery policy
    private DeliveryPolicy createValidPolicy() {

        return new DeliveryPolicy(
                "Nablus",
                new BigDecimal("10.00")
        );
    }

    // ------------------------------------------
    // US2.1 - Place a Food Order
    // ------------------------------------------

    @Test
    void testCreateOrderSuccessfully()
            throws SQLException {

        Order order = createValidOrder();

        when(repository.saveOrder(order))
                .thenReturn(10);

        int orderId = service.createOrder(order);

        assertEquals(10, orderId);
        verify(repository).saveOrder(order);
    }

    @Test
    void testNullOrderIsRejected()
            throws SQLException {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.createOrder(null)
        );

        verify(repository, never()).saveOrder(any());
    }

    @Test
    void testEmptyOrderIsRejected()
            throws SQLException {

        Order emptyOrder = mock(Order.class);

        when(emptyOrder.getItems())
                .thenReturn(List.of());

        assertThrows(
                IllegalArgumentException.class,
                () -> service.createOrder(emptyOrder)
        );

        verify(repository, never())
                .saveOrder(any());
    }

    @Test
    void testDatabaseFailureIsHandled()
            throws SQLException {

        Order order = createValidOrder();

        when(repository.saveOrder(order))
                .thenThrow(
                        new SQLException("Database error")
                );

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

    // ------------------------------------------
    // US2.4 - Existing Cancellation Tests
    // ------------------------------------------

    @Test
    void testCancelOrderSuccessfully()
            throws SQLException {

        int orderId = 10;

        when(repository.cancelOrder(orderId))
                .thenReturn(true);

        boolean result =
                service.cancelOrder(orderId);

        assertTrue(result);

        verify(repository).cancelOrder(orderId);
    }

    @Test
    void testCancelOrderReturnsFalse()
            throws SQLException {

        int orderId = 20;

        when(repository.cancelOrder(orderId))
                .thenReturn(false);

        boolean result =
                service.cancelOrder(orderId);

        assertFalse(result);

        verify(repository).cancelOrder(orderId);
    }

    @Test
    void testInvalidOrderIdIsRejected()
            throws SQLException {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.cancelOrder(0)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.cancelOrder(-1)
        );

        verify(repository, never())
                .cancelOrder(anyInt());
    }

    @Test
    void testCancelOrderDatabaseFailureIsHandled()
            throws SQLException {

        int orderId = 30;

        when(repository.cancelOrder(orderId))
                .thenThrow(
                        new SQLException("Database error")
                );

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

    // ------------------------------------------
    // US2.4 - Customer-Specific Cancellation
    // ------------------------------------------

    @Test
    void testCustomerCanCancelOwnPendingOrder()
            throws SQLException {

        int orderId = 40;
        int customerId = 1;

        when(repository.cancelOrder(
                orderId, customerId))
                .thenReturn(true);

        boolean result =
                service.cancelOrder(
                        orderId, customerId
                );

        assertTrue(result);

        verify(repository).cancelOrder(
                orderId, customerId
        );

        verify(repository, never())
                .cancelOrder(anyInt());
    }

    @Test
    void testCustomerCancellationReturnsFalse()
            throws SQLException {

        int orderId = 41;
        int customerId = 2;

        when(repository.cancelOrder(
                orderId, customerId))
                .thenReturn(false);

        boolean result =
                service.cancelOrder(
                        orderId, customerId
                );

        assertFalse(result);

        verify(repository).cancelOrder(
                orderId, customerId
        );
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

        when(repository.cancelOrder(
                orderId, customerId))
                .thenThrow(
                        new SQLException("Database error")
                );

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> service.cancelOrder(
                        orderId, customerId
                )
        );

        assertInstanceOf(
                SQLException.class,
                exception.getCause()
        );

        verify(repository).cancelOrder(
                orderId, customerId
        );
    }

    // ------------------------------------------
    // US2.3 - Delivery Policy Validation Tests
    // ------------------------------------------

    @Test
    void testValidDeliveryPolicyAccepted() {

        Order order = createValidOrder();
        DeliveryPolicy policy =
                createValidPolicy();

        assertDoesNotThrow(
                () -> service.validateDeliveryPolicy(
                        order,
                        "Nablus",
                        "Rafidia Street, Building 12",
                        policy
                )
        );
    }

    @Test
    void testOutsideDeliveryZoneRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.validateDeliveryPolicy(
                        createValidOrder(),
                        "Ramallah",
                        "Main Street, Building 15",
                        createValidPolicy()
                )
        );
    }

    @Test
    void testOrderBelowMinimumRejected() {

        MenuItem menuItem = new MenuItem(
                1, 1, "Pizza", 5.00, true
        );

        Order order = new Order(
                1, 1, 1,
                List.of(
                        new OrderItem(menuItem, 1)
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.validateDeliveryPolicy(
                        order,
                        "Nablus",
                        "Rafidia Street, Building 12",
                        createValidPolicy()
                )
        );
    }

    @Test
    void testOrderEqualToMinimumAccepted() {

        assertDoesNotThrow(
                () -> service.validateDeliveryPolicy(
                        createValidOrder(),
                        "Nablus",
                        "Rafidia Street, Building 12",
                        createValidPolicy()
                )
        );
    }

    @Test
    void testEmptyDeliveryAddressRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.validateDeliveryPolicy(
                        createValidOrder(),
                        "Nablus",
                        "",
                        createValidPolicy()
                )
        );
    }

    @Test
    void testIncompleteDeliveryAddressRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.validateDeliveryPolicy(
                        createValidOrder(),
                        "Nablus",
                        "Main Street",
                        createValidPolicy()
                )
        );
    }

    @Test
    void testEmptyDeliveryZoneRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.validateDeliveryPolicy(
                        createValidOrder(),
                        "",
                        "Rafidia Street, Building 12",
                        createValidPolicy()
                )
        );
    }

    @Test
    void testNullOrderAndPolicyRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.validateDeliveryPolicy(
                        null,
                        "Nablus",
                        "Rafidia Street, Building 12",
                        createValidPolicy()
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.validateDeliveryPolicy(
                        createValidOrder(),
                        "Nablus",
                        "Rafidia Street, Building 12",
                        null
                )
        );
    }

    // ------------------------------------------
    // US2.3 - Create Order With Delivery Tests
    // ------------------------------------------

    @Test
    void testCreateOrderWithValidDeliveryDetails()
            throws SQLException {

        OrderRepository orderRepo =
                mock(OrderRepository.class);

        RestaurantRepository restaurantRepo =
                mock(RestaurantRepository.class);

        OrderService testedService =
                new OrderService(
                        orderRepo, restaurantRepo
                );

        Order order = createValidOrder();

        when(restaurantRepo.getDeliveryPolicy(1))
                .thenReturn(createValidPolicy());

        when(orderRepo.saveOrder(
                eq(order),
                eq("Nablus"),
                eq("Rafidia Street, Building 12")
        )).thenReturn(55);

        int savedId = testedService.createOrder(
                order,
                "Nablus",
                "Rafidia Street, Building 12"
        );

        assertEquals(55, savedId);

        verify(restaurantRepo)
                .getDeliveryPolicy(1);

        verify(orderRepo).saveOrder(
                order,
                "Nablus",
                "Rafidia Street, Building 12"
        );

        verify(orderRepo, never())
                .saveOrder(any(Order.class));
    }

    @Test
    void testCreateOrderOutsideZoneNotSaved()
            throws SQLException {

        RestaurantRepository restaurantRepo =
                mock(RestaurantRepository.class);

        OrderRepository orderRepo =
                mock(OrderRepository.class);

        OrderService testedService =
                new OrderService(
                        orderRepo, restaurantRepo
                );

        when(restaurantRepo.getDeliveryPolicy(1))
                .thenReturn(createValidPolicy());

        assertThrows(
                IllegalArgumentException.class,
                () -> testedService.createOrder(
                        createValidOrder(),
                        "Ramallah",
                        "Main Street, Building 15"
                )
        );

        verify(orderRepo, never()).saveOrder(
                any(Order.class),
                anyString(),
                anyString()
        );
    }

    @Test
    void testCreateOrderBelowMinimumNotSaved()
            throws SQLException {

        RestaurantRepository restaurantRepo =
                mock(RestaurantRepository.class);

        OrderRepository orderRepo =
                mock(OrderRepository.class);

        OrderService testedService =
                new OrderService(
                        orderRepo, restaurantRepo
                );

        when(restaurantRepo.getDeliveryPolicy(1))
                .thenReturn(createValidPolicy());

        MenuItem menuItem = new MenuItem(
                1, 1, "Pizza", 5.00, true
        );

        Order smallOrder = new Order(
                1, 1, 1,
                List.of(
                        new OrderItem(menuItem, 1)
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> testedService.createOrder(
                        smallOrder,
                        "Nablus",
                        "Rafidia Street, Building 12"
                )
        );

        verify(orderRepo, never()).saveOrder(
                any(Order.class),
                anyString(),
                anyString()
        );
    }

    @Test
    void testCreateOrderInvalidAddressNotSaved()
            throws SQLException {

        RestaurantRepository restaurantRepo =
                mock(RestaurantRepository.class);

        OrderRepository orderRepo =
                mock(OrderRepository.class);

        OrderService testedService =
                new OrderService(
                        orderRepo, restaurantRepo
                );

        when(restaurantRepo.getDeliveryPolicy(1))
                .thenReturn(createValidPolicy());

        assertThrows(
                IllegalArgumentException.class,
                () -> testedService.createOrder(
                        createValidOrder(),
                        "Nablus",
                        "Street"
                )
        );

        verify(orderRepo, never()).saveOrder(
                any(Order.class),
                anyString(),
                anyString()
        );
    }

    @Test
    void testCreateOrderClosedRestaurantNotSaved()
            throws SQLException {

        RestaurantRepository restaurantRepo =
                mock(RestaurantRepository.class);

        OrderRepository orderRepo =
                mock(OrderRepository.class);

        OrderService testedService =
                new OrderService(
                        orderRepo, restaurantRepo
                );

        when(restaurantRepo.getDeliveryPolicy(1))
                .thenReturn(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> testedService.createOrder(
                        createValidOrder(),
                        "Nablus",
                        "Rafidia Street, Building 12"
                )
        );

        verify(orderRepo, never()).saveOrder(
                any(Order.class),
                anyString(),
                anyString()
        );
    }

    @Test
    void testCreateOrderDeliveryDatabaseFailure()
            throws SQLException {

        RestaurantRepository restaurantRepo =
                mock(RestaurantRepository.class);

        OrderRepository orderRepo =
                mock(OrderRepository.class);

        OrderService testedService =
                new OrderService(
                        orderRepo, restaurantRepo
                );

        when(restaurantRepo.getDeliveryPolicy(1))
                .thenThrow(
                        new SQLException("Database error")
                );

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> testedService.createOrder(
                        createValidOrder(),
                        "Nablus",
                        "Rafidia Street, Building 12"
                )
        );

        assertInstanceOf(
                SQLException.class,
                exception.getCause()
        );

        verify(orderRepo, never()).saveOrder(
                any(Order.class),
                anyString(),
                anyString()
        );
    }
}
