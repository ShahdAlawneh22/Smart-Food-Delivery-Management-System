package com.delivery.service;

/**
 * Defines the contract for notification service operations.
 */
public interface NotificationService {

    /**
     * Performs the notify customer operation.
     *
     * @param customerId the customer id value
     * @param message the message value
     */
    void notifyCustomer(int customerId, String message);

}