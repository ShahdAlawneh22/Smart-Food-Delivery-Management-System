package com.delivery.service;

/**
 * Defines the contract for order observer operations.
 */
public interface OrderObserver {

    /**
     * Performs the on order event operation.
     *
     * @param orderId the order id value
     * @param customerId the customer id value
     * @param eventType the event type value
     */
    void onOrderEvent(int orderId, int customerId, String eventType);

}