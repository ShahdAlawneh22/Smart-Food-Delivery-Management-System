package com.delivery.domain;

/** Identifies the supported customer order types. */
public enum OrderType {
    /** Order following the restaurant's normal delivery policy. */
    STANDARD,
    /** Order that includes an additional express delivery charge. */
    EXPRESS,
    /** Order requested for a future delivery time. */
    SCHEDULED
}
