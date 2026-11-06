
package com.delivery.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.sql.SQLException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.delivery.domain.OrderStatus;
import com.delivery.persistence.OrderRepository;

class OrderStatusServiceAdditionalTest {

    private OrderRepository repository;
    private NotificationService notifications;
    private OrderEventPublisher publisher;
    private OrderStatusService service;

    @BeforeEach
    void setUp() {
        repository = mock(OrderRepository.class);
        notifications = mock(NotificationService.class);
        publisher = mock(OrderEventPublisher.class);

        service = new OrderStatusService(
                repository,
                notifications,
                publisher
        );
    }

    @Test
    void testDefaultConstructor() {
        assertNotNull(new OrderStatusService());
    }

    @Test
    void testNullRepositoryRejected() {
        assertThrows(
                NullPointerException.class,
                () -> new OrderStatusService(
                        null, notifications, publisher
                )
        );
    }

    @Test
    void testNullNotificationServiceRejected() {
        assertThrows(
                NullPointerException.class,
                () -> new OrderStatusService(
                        repository, null, publisher
                )
        );
    }

    @Test
    void testNullPublisherRejected() {
        assertThrows(
                NullPointerException.class,
                () -> new OrderStatusService(
                        repository, notifications, null
                )
        );
    }

    @Test
    void testNegativeOrderIdRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.updateOrderStatus(
                        -1, 2, OrderStatus.PREPARING
                )
        );

        verifyNoInteractions(
                repository, notifications, publisher
        );
    }

    @Test
    void testZeroCustomerIdRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.updateOrderStatus(
                        10, 0, OrderStatus.READY
                )
        );

        verifyNoInteractions(
                repository, notifications, publisher
        );
    }

    @Test
    void testNegativeCustomerIdRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.updateOrderStatus(
                        10, -2, OrderStatus.READY
                )
        );

        verifyNoInteractions(
                repository, notifications, publisher
        );
    }

    @Test
    void testNullOrderStatusRejected() {
        assertThrows(
                NullPointerException.class,
                () -> service.updateOrderStatus(
                        10, 2, null
                )
        );

        verifyNoInteractions(
                repository, notifications, publisher
        );
    }

    @Test
    void testDatabaseExceptionPreservesCause()
            throws SQLException {

        SQLException databaseError =
                new SQLException("Database unavailable");

        when(repository.updateOrderStatus(
                10, 2, OrderStatus.READY
        )).thenThrow(databaseError);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> service.updateOrderStatus(
                        10, 2, OrderStatus.READY
                )
        );

        assertEquals(
                "Unable to update order status",
                exception.getMessage()
        );

        assertSame(
                databaseError,
                exception.getCause()
        );

        verifyNoInteractions(notifications, publisher);
    }

    @Test
    void testNotificationFailureDoesNotPreventUpdate()
            throws SQLException {

        when(repository.updateOrderStatus(
                10, 2, OrderStatus.PREPARING
        )).thenReturn(true);

        doThrow(new IllegalStateException(
                "Mock notification failure"
        )).when(notifications).notifyCustomer(
                2, "Your order #10 is now PREPARING"
        );

        boolean result = service.updateOrderStatus(
                10, 2, OrderStatus.PREPARING
        );

        assertTrue(result);

        verify(publisher).publishEvent(
                10, 2, "PREPARING"
        );
    }

    @Test
    void testPublisherFailureDoesNotPreventUpdate()
            throws SQLException {

        when(repository.updateOrderStatus(
                10, 2, OrderStatus.READY
        )).thenReturn(true);

        doThrow(new IllegalStateException(
                "Mock publisher failure"
        )).when(publisher).publishEvent(
                10, 2, "READY"
        );

        boolean result = service.updateOrderStatus(
                10, 2, OrderStatus.READY
        );

        assertTrue(result);

        verify(notifications).notifyCustomer(
                2, "Your order #10 is now READY"
        );
    }

    @Test
    void testBothNotificationSystemsFailButUpdateSucceeds()
            throws SQLException {

        when(repository.updateOrderStatus(
                10, 2, OrderStatus.OUT_FOR_DELIVERY
        )).thenReturn(true);

        doThrow(new IllegalStateException(
                "Mock notification failure"
        )).when(notifications).notifyCustomer(
                2,
                "Your order #10 is now OUT_FOR_DELIVERY"
        );

        doThrow(new IllegalStateException(
                "Mock event failure"
        )).when(publisher).publishEvent(
                10, 2, "OUT_FOR_DELIVERY"
        );

        assertTrue(service.updateOrderStatus(
                10, 2, OrderStatus.OUT_FOR_DELIVERY
        ));

        verify(repository).updateOrderStatus(
                10, 2, OrderStatus.OUT_FOR_DELIVERY
        );
    }

    @Test
    void testRejectedUpdateDoesNotPublishEvent()
            throws SQLException {

        when(repository.updateOrderStatus(
                20, 3, OrderStatus.READY
        )).thenReturn(false);

        assertFalse(service.updateOrderStatus(
                20, 3, OrderStatus.READY
        ));

        verifyNoInteractions(notifications, publisher);
    }
}
