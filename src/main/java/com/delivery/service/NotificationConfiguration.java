
package com.delivery.service;

import com.delivery.persistence.UserRepository;

/**
 * Provides the notification configuration component of the Smart Food Delivery Management System.
 */
public final class NotificationConfiguration {

    private NotificationConfiguration() {
        // Utility class
    }

    /**
     * Creates email publisher.
     *
     * @return the result of this operation
     */
    public static OrderEventPublisher createEmailPublisher() {

        OrderEventPublisher publisher =
                new OrderEventPublisher();

        EmailSender emailSender =
                new SmtpEmailSender();

        EmailNotificationObserver emailObserver =
                new EmailNotificationObserver(
                        new UserRepository(),
                        emailSender
                );

        publisher.addObserver(emailObserver);

        return publisher;
    }
}
