package com.delivery.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.sql.SQLException;

import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import com.delivery.domain.OrderStatus;
import com.delivery.persistence.OrderRepository;

class OrderStatusServiceTest {

    @Test
    void testPreparingStatusGeneratesNotification()
            throws SQLException {

        OrderRepository repository = mock(OrderRepository.class);
        NotificationService notifications =
                mock(NotificationService.class);

        when(repository.updateOrderStatus(
                10, 2, OrderStatus.PREPARING))
                .thenReturn(true);

        OrderStatusService service =
                new OrderStatusService(repository, notifications);

        boolean updated = service.updateOrderStatus(
                10, 2, OrderStatus.PREPARING);

        assertTrue(updated);

        verify(notifications).notifyCustomer(
                2, "Your order #10 is now PREPARING");
    }

    @Test
    void testReadyStatusGeneratesNotification()
            throws SQLException {

        OrderRepository repository = mock(OrderRepository.class);
        NotificationService notifications =
                mock(NotificationService.class);

        when(repository.updateOrderStatus(
                10, 2, OrderStatus.READY))
                .thenReturn(true);

        OrderStatusService service =
                new OrderStatusService(repository, notifications);

        assertTrue(service.updateOrderStatus(
                10, 2, OrderStatus.READY));

        verify(notifications).notifyCustomer(
                2, "Your order #10 is now READY");
    }

    @Test
    void testFailedStatusUpdateDoesNotNotify()
            throws SQLException {

        OrderRepository repository = mock(OrderRepository.class);
        NotificationService notifications =
                mock(NotificationService.class);

        when(repository.updateOrderStatus(
                10, 2, OrderStatus.PREPARING))
                .thenReturn(false);

        OrderStatusService service =
                new OrderStatusService(repository, notifications);

        assertFalse(service.updateOrderStatus(
                10, 2, OrderStatus.PREPARING));

        verifyNoInteractions(notifications);
    }

    @Test
    void testDatabaseErrorDoesNotNotify()
            throws SQLException {

        OrderRepository repository = mock(OrderRepository.class);
        NotificationService notifications =
                mock(NotificationService.class);

        when(repository.updateOrderStatus(
                10, 2, OrderStatus.READY))
                .thenThrow(new SQLException("Database error"));

        OrderStatusService service =
                new OrderStatusService(repository, notifications);

        assertThrows(IllegalStateException.class,
                () -> service.updateOrderStatus(
                        10, 2, OrderStatus.READY));

        verifyNoInteractions(notifications);
    }

    @Test
    void testInvalidOrderIdDoesNotNotify() {

        OrderRepository repository = mock(OrderRepository.class);
        NotificationService notifications =
                mock(NotificationService.class);

        OrderStatusService service =
                new OrderStatusService(repository, notifications);

        assertThrows(IllegalArgumentException.class,
                () -> service.updateOrderStatus(
                        0, 2, OrderStatus.PREPARING));

        verifyNoInteractions(repository, notifications);
    }

    @Test
    void testRepositoryUpdateHappensBeforeNotification()
            throws SQLException {

        OrderRepository repository = mock(OrderRepository.class);
        NotificationService notifications =
                mock(NotificationService.class);

        when(repository.updateOrderStatus(
                10, 2, OrderStatus.OUT_FOR_DELIVERY))
                .thenReturn(true);

        OrderStatusService service =
                new OrderStatusService(repository, notifications);

        assertTrue(service.updateOrderStatus(
                10, 2, OrderStatus.OUT_FOR_DELIVERY));

        InOrder sequence = inOrder(repository, notifications);

        sequence.verify(repository).updateOrderStatus(
                10, 2, OrderStatus.OUT_FOR_DELIVERY);

        sequence.verify(notifications).notifyCustomer(
                2, "Your order #10 is now OUT_FOR_DELIVERY");
    }
    
    

@Test
void testSuccessfulStatusUpdatePublishesObserverEvent()
        throws SQLException {

    OrderRepository repository = mock(OrderRepository.class);
    NotificationService notifications =
            mock(NotificationService.class);
    OrderEventPublisher publisher =
            mock(OrderEventPublisher.class);

    when(repository.updateOrderStatus(
            10, 2, OrderStatus.PREPARING))
            .thenReturn(true);

    OrderStatusService service = new OrderStatusService(
            repository, notifications, publisher);

    assertTrue(service.updateOrderStatus(
            10, 2, OrderStatus.PREPARING));

    verify(publisher, times(1)).publishEvent(
            10, 2, "PREPARING");

    verify(notifications).notifyCustomer(
            2, "Your order #10 is now PREPARING");
}

@Test
void testFailedStatusUpdateDoesNotPublishObserverEvent()
        throws SQLException {

    OrderRepository repository = mock(OrderRepository.class);
    NotificationService notifications =
            mock(NotificationService.class);
    OrderEventPublisher publisher =
            mock(OrderEventPublisher.class);

    when(repository.updateOrderStatus(
            10, 2, OrderStatus.READY))
            .thenReturn(false);

    OrderStatusService service = new OrderStatusService(
            repository, notifications, publisher);

    assertFalse(service.updateOrderStatus(
            10, 2, OrderStatus.READY));

    verifyNoInteractions(publisher, notifications);
}

}