
package com.delivery.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.sql.SQLException;

import org.junit.jupiter.api.Test;

import com.delivery.persistence.UserRepository;

class EmailNotificationObserverTest {

    @Test
    void testPreparingEventSendsEmail() throws SQLException {

        UserRepository users = mock(UserRepository.class);
        EmailSender sender = mock(EmailSender.class);

        when(users.findEmailByUserId(1))
                .thenReturn("customer@example.com");

        EmailNotificationObserver observer =
                new EmailNotificationObserver(users, sender);

        observer.onOrderEvent(25, 1, "PREPARING");

        verify(sender).sendEmail(
                "customer@example.com",
                "Smart Food Delivery - Order Update",
                "Your order #25 is being prepared."
        );
    }

    @Test
    void testDriverAssignedEventSendsEmail() throws SQLException {

        UserRepository users = mock(UserRepository.class);
        EmailSender sender = mock(EmailSender.class);

        when(users.findEmailByUserId(1))
                .thenReturn("customer@example.com");

        EmailNotificationObserver observer =
                new EmailNotificationObserver(users, sender);

        observer.onOrderEvent(25, 1, "DRIVER_ASSIGNED");

        verify(sender).sendEmail(
                "customer@example.com",
                "Smart Food Delivery - Order Update",
                "A delivery driver has been assigned to order #25."
        );
    }

    @Test
    void testOutForDeliveryEventSendsEmail() throws SQLException {

        UserRepository users = mock(UserRepository.class);
        EmailSender sender = mock(EmailSender.class);

        when(users.findEmailByUserId(1))
                .thenReturn("customer@example.com");

        EmailNotificationObserver observer =
                new EmailNotificationObserver(users, sender);

        observer.onOrderEvent(25, 1, "OUT_FOR_DELIVERY");

        verify(sender).sendEmail(
                "customer@example.com",
                "Smart Food Delivery - Order Update",
                "Your order #25 is on its way."
        );
    }

    @Test
    void testMissingCustomerEmailDoesNotSend() throws SQLException {

        UserRepository users = mock(UserRepository.class);
        EmailSender sender = mock(EmailSender.class);

        when(users.findEmailByUserId(3))
                .thenReturn(null);

        EmailNotificationObserver observer =
                new EmailNotificationObserver(users, sender);

        observer.onOrderEvent(25, 3, "READY");

        verifyNoInteractions(sender);
    }

    @Test
    void testDatabaseErrorDoesNotSendEmail() throws SQLException {

        UserRepository users = mock(UserRepository.class);
        EmailSender sender = mock(EmailSender.class);

        when(users.findEmailByUserId(1))
                .thenThrow(new SQLException("Database unavailable"));

        EmailNotificationObserver observer =
                new EmailNotificationObserver(users, sender);

        assertThrows(IllegalStateException.class,
                () -> observer.onOrderEvent(25, 1, "READY"));

        verifyNoInteractions(sender);
    }

    @Test
    void testInvalidOrderIdDoesNotSendEmail() {

        UserRepository users = mock(UserRepository.class);
        EmailSender sender = mock(EmailSender.class);

        EmailNotificationObserver observer =
                new EmailNotificationObserver(users, sender);

        assertThrows(IllegalArgumentException.class,
                () -> observer.onOrderEvent(0, 1, "PREPARING"));

        verifyNoInteractions(users, sender);
    }
}
