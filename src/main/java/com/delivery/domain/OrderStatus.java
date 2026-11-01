
package com.delivery.domain;

/**
 * Represents the supported order status values.
 */
public enum OrderStatus {

    /** Order has been placed and is waiting for confirmation. */
    PENDING,

    /** Order has been confirmed by the restaurant. */
    CONFIRMED,

    /** Restaurant is preparing the order. */
    PREPARING,

    /** Order is ready for delivery. */
    READY,

    /** Driver is delivering the order. */
    OUT_FOR_DELIVERY,

    /** Order has been delivered successfully. */
    DELIVERED,

    /** Order has been cancelled. */
    CANCELLED
}
