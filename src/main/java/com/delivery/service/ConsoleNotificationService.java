package com.delivery.service;

/**
 * Provides the console notification service component of the Smart Food Delivery Management System.
 */
public class ConsoleNotificationService implements NotificationService {

    /**
     * Creates a ConsoleNotificationService instance.
     */
    public ConsoleNotificationService() {
    }
    /**
     * Performs the notify customer operation.
     *
     * @param customerId the customer id value
     * @param message the message value
     */


    @Override
    public void notifyCustomer(int customerId, String message) {

        if (customerId <= 0) {
            throw new IllegalArgumentException(
                    "Customer ID must be positive");
        }

        if (message == null || message.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Notification message cannot be empty");
        }

        System.out.println(
                "[NOTIFICATION] Customer ID: " + customerId
                + " | Message: " + message.trim()
        );
    }
}