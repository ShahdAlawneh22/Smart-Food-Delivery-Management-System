package com.delivery.domain;

/** Identifies the supported driver vehicle types. */
public enum DriverType {
    /** Legacy driver with no vehicle-specific capacity configured. */
    GENERIC,
    /** Bicycle driver with a configured delivery distance limit. */
    BICYCLE,
    /** Motorcycle driver with a configured medium-distance limit. */
    MOTORCYCLE,
    /** Car driver with a configured order-item capacity. */
    CAR,
    /** Electric vehicle driver with a configured battery range. */
    ELECTRIC_VEHICLE
}
