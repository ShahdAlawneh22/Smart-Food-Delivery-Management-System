
package com.delivery.domain;

/**
 * Represents the status of a cash payment.
 *
 * <p>PENDING means cash has not yet been collected.
 * PAID means the cash payment was received and confirmed.</p>
 */
public enum PaymentStatus {

    /**
     * Payment is awaiting cash collection.
     */
    PENDING,

    /**
     * Cash payment has been received successfully.
     */
    PAID
}
