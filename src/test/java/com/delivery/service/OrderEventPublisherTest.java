
package com.delivery.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;

class OrderEventPublisherTest {

    @Test
    void testRegisteredObserverReceivesEvent() {

        OrderEventPublisher publisher =
                new OrderEventPublisher();

        OrderObserver observer = mock(OrderObserver.class);

        publisher.addObserver(observer);
        publisher.publishEvent(10, 1, "PREPARING");

        verify(observer).onOrderEvent(
                10, 1, "PREPARING");
    }

    @Test
    void testMultipleObserversReceiveEvent() {

        OrderEventPublisher publisher =
                new OrderEventPublisher();

        OrderObserver customerObserver =
                mock(OrderObserver.class);

        OrderObserver restaurantObserver =
                mock(OrderObserver.class);

        publisher.addObserver(customerObserver);
        publisher.addObserver(restaurantObserver);

        publisher.publishEvent(
                10, 1, "DRIVER_ASSIGNED");

        verify(customerObserver).onOrderEvent(
                10, 1, "DRIVER_ASSIGNED");

        verify(restaurantObserver).onOrderEvent(
                10, 1, "DRIVER_ASSIGNED");
    }

    @Test
    void testRemovedObserverDoesNotReceiveEvent() {

        OrderEventPublisher publisher =
                new OrderEventPublisher();

        OrderObserver observer = mock(OrderObserver.class);

        publisher.addObserver(observer);
        publisher.removeObserver(observer);

        publisher.publishEvent(10, 1, "READY");

        verifyNoInteractions(observer);
    }

    @Test
    void testDuplicateRegistrationDoesNotDuplicateNotification() {

        OrderEventPublisher publisher =
                new OrderEventPublisher();

        OrderObserver observer = mock(OrderObserver.class);

        publisher.addObserver(observer);
        publisher.addObserver(observer);

        publisher.publishEvent(10, 1, "PREPARING");

        verify(observer, times(1)).onOrderEvent(
                10, 1, "PREPARING");
    }

    @Test
    void testInvalidEventIsRejected() {

        OrderEventPublisher publisher =
                new OrderEventPublisher();

        OrderObserver observer = mock(OrderObserver.class);
        publisher.addObserver(observer);

        assertThrows(IllegalArgumentException.class,
                () -> publisher.publishEvent(
                        0, 1, "PREPARING"));

        assertThrows(IllegalArgumentException.class,
                () -> publisher.publishEvent(
                        10, 1, " "));

        verifyNoInteractions(observer);
    }

    @Test
    void testNullObserverCannotBeRegistered() {

        OrderEventPublisher publisher =
                new OrderEventPublisher();

        assertThrows(NullPointerException.class,
                () -> publisher.addObserver(null));
    }
}
