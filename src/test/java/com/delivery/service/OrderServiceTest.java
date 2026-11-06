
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

    private static final String ZONE = "Nablus";
    private static final String ADDRESS =
            "Rafidia Street, Building 12";

    private final OrderRepository repository =
            mock(OrderRepository.class);

    private final RestaurantRepository restaurantRepository =
            mock(RestaurantRepository.class);

    private final OrderService service =
            new OrderService(repository, restaurantRepository);

    private Order createValidOrder() {
        MenuItem menuItem = new MenuItem(
                1, 1, "Pizza", 5.00, true
        );

        return new Order(
                1, 1, 1,
                List.of(new OrderItem(menuItem, 2))
        );
    }

    private DeliveryPolicy createValidPolicy() {
        return new DeliveryPolicy(
                ZONE,
                new BigDecimal("10.00")
        );
    }

    private void mockValidRestaurantPolicy()
            throws SQLException {
        when(restaurantRepository.getDeliveryPolicy(1))
                .thenReturn(createValidPolicy());
    }

    // ==========================================
    // US2.1 - Place a Food Order
    // ==========================================

    @Test
    void testCreateOrderSuccessfully()
            throws SQLException {

        Order order = createValidOrder();
        mockValidRestaurantPolicy();

        when(repository.saveOrder(
                order, ZONE, ADDRESS
        )).thenReturn(10);

        int orderId = service.createOrder(
                order, ZONE, ADDRESS
        );

        assertEquals(10, orderId);

        verify(restaurantRepository)
                .getDeliveryPolicy(1);

        verify(repository).saveOrder(
                order, ZONE, ADDRESS
        );
    }

    @Test
    void testNullOrderIsRejected()
            throws SQLException {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.createOrder(
                        null, ZONE, ADDRESS
                )
        );

        verifyNoInteractions(repository);
        verifyNoInteractions(restaurantRepository);
    }

    @Test
    void testEmptyOrderIsRejected()
            throws SQLException {

        Order emptyOrder = mock(Order.class);

        when(emptyOrder.getItems())
                .thenReturn(List.of());

        assertThrows(
                IllegalArgumentException.class,
                () -> service.createOrder(
                        emptyOrder, ZONE, ADDRESS
                )
        );

        verifyNoInteractions(repository);
        verifyNoInteractions(restaurantRepository);
    }

    @Test
    void testDatabaseFailureIsHandled()
            throws SQLException {

        Order order = createValidOrder();
        mockValidRestaurantPolicy();

        when(repository.saveOrder(
                order, ZONE, ADDRESS
        )).thenThrow(new SQLException("Database error"));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> service.createOrder(
                        order, ZONE, ADDRESS
                )
        );

        assertInstanceOf(
                SQLException.class,
                exception.getCause()
        );

        verify(repository).saveOrder(
                order, ZONE, ADDRESS
        );
    }

    @Test
    void testNullRepositoryIsRejected() {

        assertThrows(
                NullPointerException.class,
                () -> new OrderService(
                        null, restaurantRepository
                )
        );

        assertThrows(
                NullPointerException.class,
                () -> new OrderService(
                        repository, null
                )
        );
    }

    // ==========================================
    // US2.4 - Cancellation Tests
    // ==========================================

    @Test
    void testCancelOrderSuccessfully()
            throws SQLException {

        int orderId = 10;
        int customerId = 1;

        when(repository.cancelOrder(
                orderId, customerId
        )).thenReturn(true);

        boolean result = service.cancelOrder(
                orderId, customerId
        );

        assertTrue(result);

        verify(repository).cancelOrder(
                orderId, customerId
        );
    }

    @Test
    void testCancelOrderReturnsFalse()
            throws SQLException {

        int orderId = 20;
        int customerId = 1;

        when(repository.cancelOrder(
                orderId, customerId
        )).thenReturn(false);

        boolean result = service.cancelOrder(
                orderId, customerId
        );

        assertFalse(result);

        verify(repository).cancelOrder(
                orderId, customerId
        );
    }

    @Test
    void testInvalidOrderIdIsRejected()
            throws SQLException {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.cancelOrder(0, 1)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.cancelOrder(-1, 1)
        );

        verifyNoInteractions(repository);
    }

    @Test
    void testCancelOrderDatabaseFailureIsHandled()
            throws SQLException {

        int orderId = 30;
        int customerId = 1;

        when(repository.cancelOrder(
                orderId, customerId
        )).thenThrow(new SQLException("Database error"));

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

    // ==========================================
    // US2.4 - Customer-Specific Cancellation
    // ==========================================

    @Test
    void testCustomerCanCancelOwnPendingOrder()
            throws SQLException {

        int orderId = 40;
        int customerId = 1;

        when(repository.cancelOrder(
                orderId, customerId
        )).thenReturn(true);

        assertTrue(service.cancelOrder(
                orderId, customerId
        ));

        verify(repository).cancelOrder(
                orderId, customerId
        );

        
    }

    @Test
    void testCustomerCancellationReturnsFalse()
            throws SQLException {

        int orderId = 41;
        int customerId = 2;

        when(repository.cancelOrder(
                orderId, customerId
        )).thenReturn(false);

        assertFalse(service.cancelOrder(
                orderId, customerId
        ));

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

        verifyNoInteractions(repository);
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

        verifyNoInteractions(repository);
    }

    @Test
    void testCustomerCancellationDatabaseFailureIsHandled()
            throws SQLException {

        int orderId = 42;
        int customerId = 1;

        when(repository.cancelOrder(
                orderId, customerId
        )).thenThrow(new SQLException("Database error"));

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

    // ==========================================
    // US2.3 - Delivery Policy Validation
    // ==========================================

    @Test
    void testValidDeliveryPolicyAccepted() {

        assertDoesNotThrow(
                () -> service.validateDeliveryPolicy(
                        createValidOrder(),
                        ZONE,
                        ADDRESS,
                        createValidPolicy()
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
                        ADDRESS,
                        createValidPolicy()
                )
        );
    }

    @Test
    void testOrderBelowMinimumRejected() {

        MenuItem menuItem = new MenuItem(
                1, 1, "Pizza", 5.00, true
        );

        Order smallOrder = new Order(
                1, 1, 1,
                List.of(new OrderItem(menuItem, 1))
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.validateDeliveryPolicy(
                        smallOrder,
                        ZONE,
                        ADDRESS,
                        createValidPolicy()
                )
        );
    }

    @Test
    void testOrderEqualToMinimumAccepted() {

        assertDoesNotThrow(
                () -> service.validateDeliveryPolicy(
                        createValidOrder(),
                        ZONE,
                        ADDRESS,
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
                        ZONE,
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
                        ZONE,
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
                        ADDRESS,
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
                        ZONE,
                        ADDRESS,
                        createValidPolicy()
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.validateDeliveryPolicy(
                        createValidOrder(),
                        ZONE,
                        ADDRESS,
                        null
                )
        );
    }

    // ==========================================
    // US2.3 - Create Order With Delivery
    // ==========================================

    @Test
    void testCreateOrderWithValidDeliveryDetails()
            throws SQLException {

        Order order = createValidOrder();
        mockValidRestaurantPolicy();

        when(repository.saveOrder(
                order, ZONE, ADDRESS
        )).thenReturn(55);

        int savedId = service.createOrder(
                order, ZONE, ADDRESS
        );

        assertEquals(55, savedId);

        verify(restaurantRepository)
                .getDeliveryPolicy(1);

        verify(repository).saveOrder(
                order, ZONE, ADDRESS
        );

        
    }

    @Test
    void testCreateOrderOutsideZoneNotSaved()
            throws SQLException {

        mockValidRestaurantPolicy();

        assertThrows(
                IllegalArgumentException.class,
                () -> service.createOrder(
                        createValidOrder(),
                        "Ramallah",
                        ADDRESS
                )
        );

        verifyNoInteractions(repository);
    }

    @Test
    void testCreateOrderBelowMinimumNotSaved()
            throws SQLException {

        mockValidRestaurantPolicy();

        MenuItem menuItem = new MenuItem(
                1, 1, "Pizza", 5.00, true
        );

        Order smallOrder = new Order(
                1, 1, 1,
                List.of(new OrderItem(menuItem, 1))
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.createOrder(
                        smallOrder,
                        ZONE,
                        ADDRESS
                )
        );

        verifyNoInteractions(repository);
    }

    @Test
    void testCreateOrderInvalidAddressNotSaved()
            throws SQLException {

        mockValidRestaurantPolicy();

        assertThrows(
                IllegalArgumentException.class,
                () -> service.createOrder(
                        createValidOrder(),
                        ZONE,
                        "Street"
                )
        );

        verifyNoInteractions(repository);
    }

    @Test
    void testCreateOrderClosedRestaurantNotSaved()
            throws SQLException {

        when(restaurantRepository.getDeliveryPolicy(1))
                .thenReturn(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.createOrder(
                        createValidOrder(),
                        ZONE,
                        ADDRESS
                )
        );

        verifyNoInteractions(repository);
    }

    @Test
    void testCreateOrderDeliveryDatabaseFailure()
            throws SQLException {

        when(restaurantRepository.getDeliveryPolicy(1))
                .thenThrow(new SQLException("Database error"));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> service.createOrder(
                        createValidOrder(),
                        ZONE,
                        ADDRESS
                )
        );

        assertInstanceOf(
                SQLException.class,
                exception.getCause()
        );

        verifyNoInteractions(repository);
    }
    

    // ==========================================
    // Additional OrderService Validation Tests
    // ==========================================

    @Test
    void testDeliveryZoneIsCaseInsensitive() {

        assertDoesNotThrow(
                () -> service.validateDeliveryPolicy(
                        createValidOrder(),
                        "nAbLuS",
                        ADDRESS,
                        createValidPolicy()
                )
        );
    }

    @Test
    void testDeliveryZoneWithSpacesIsAccepted() {

        assertDoesNotThrow(
                () -> service.validateDeliveryPolicy(
                        createValidOrder(),
                        " Nablus ",
                        ADDRESS,
                        createValidPolicy()
                )
        );
    }

    @Test
    void testWhitespaceOnlyDeliveryZoneIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.validateDeliveryPolicy(
                        createValidOrder(),
                        "   ",
                        ADDRESS,
                        createValidPolicy()
                )
        );
    }

    @Test
    void testNullDeliveryZoneIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.validateDeliveryPolicy(
                        createValidOrder(),
                        null,
                        ADDRESS,
                        createValidPolicy()
                )
        );
    }

    @Test
    void testNullDeliveryAddressIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.validateDeliveryPolicy(
                        createValidOrder(),
                        ZONE,
                        null,
                        createValidPolicy()
                )
        );
    }

    @Test
    void testWhitespaceOnlyAddressIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.validateDeliveryPolicy(
                        createValidOrder(),
                        ZONE,
                        "   ",
                        createValidPolicy()
                )
        );
    }

    @Test
    void testAddressWithoutBuildingIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.validateDeliveryPolicy(
                        createValidOrder(),
                        ZONE,
                        "Rafidia Street,",
                        createValidPolicy()
                )
        );
    }

    @Test
    void testCreateOrderWithNullZoneIsRejected()
            throws SQLException {

        Order order = createValidOrder();

        assertThrows(
                IllegalArgumentException.class,
                () -> service.createOrder(
                        order,
                        null,
                        ADDRESS
                )
        );

        verifyNoInteractions(repository);
    }

    @Test
    void testCreateOrderWithNullAddressIsRejected()
            throws SQLException {

        Order order = createValidOrder();

        assertThrows(
                IllegalArgumentException.class,
                () -> service.createOrder(
                        order,
                        ZONE,
                        null
                )
        );

        verifyNoInteractions(repository);
    }

    @Test
    void testCancelWithBothInvalidIdsIsRejected()
            throws SQLException {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.cancelOrder(0, 0)
        );

        verifyNoInteractions(repository);
    }

}
