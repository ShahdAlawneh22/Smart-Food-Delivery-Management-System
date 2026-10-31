
package com.delivery.domain;

/**
 * Represents the supported order status values.
 */
public enum OrderStatus {
    /** Represents the pending value. */
    PENDING,
    /** Represents the preparing value. */
    PREPARING,
    /** Represents the ready value. */
    READY,
    /** Represents the out_for_delivery value. */
    OUT_FOR_DELIVERY,
    /** Represents the delivered value. */
    DELIVERED,
    /** Represents the cancelled value. */
    CANCELLED
}
