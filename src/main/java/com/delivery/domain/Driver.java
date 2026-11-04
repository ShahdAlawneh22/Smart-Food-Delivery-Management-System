package com.delivery.domain;

import java.util.Objects;

/**
 * Provides the driver component of the Smart Food Delivery Management System.
 */
public class Driver {

    private final int id;
    private final String name;
    private DriverStatus status;
    private final double distanceKm;
    private final int estimatedArrivalMinutes;

    /** Returns this driver's polymorphic vehicle type.
     * @return generic for legacy Driver instances */
    public DriverType getType() { return DriverType.GENERIC; }

    /** Checks whether this driver can serve the requested delivery.
     * @param requirements delivery distance and item count
     * @return true for a legacy generic driver */
    public boolean canServe(DeliveryRequirements requirements) {
        Objects.requireNonNull(requirements, "Requirements cannot be null");
        return true;
    }

    /**
     * Creates a driver instance.
     *
     * @param id the id value
     * @param name the name value
     * @param status the status value
     * @param distanceKm the distance km value
     * @param estimatedArrivalMinutes the estimated arrival minutes value
     */
    public Driver(int id, String name, DriverStatus status,
                  double distanceKm, int estimatedArrivalMinutes) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Driver ID must be positive");
        }

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Driver name cannot be empty");
        }

        if (status == null) {
            throw new IllegalArgumentException(
                    "Driver status cannot be null");
        }

        if (!Double.isFinite(distanceKm) || distanceKm < 0) {
            throw new IllegalArgumentException(
                    "Distance must be a valid non-negative number");
        }

        if (estimatedArrivalMinutes < 0) {
            throw new IllegalArgumentException(
                    "Estimated arrival time cannot be negative");
        }

        this.id = id;
        this.name = name.trim();
        this.status = status;
        this.distanceKm = distanceKm;
        this.estimatedArrivalMinutes = estimatedArrivalMinutes;
    }

    /**
     * Returns the id.
     *
     * @return the result of this operation
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the name.
     *
     * @return the result of this operation
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the status.
     *
     * @return the result of this operation
     */
    public DriverStatus getStatus() {
        return status;
    }

    /**
     * Returns the distance km.
     *
     * @return the result of this operation
     */
    public double getDistanceKm() {
        return distanceKm;
    }

    /**
     * Returns the estimated arrival minutes.
     *
     * @return the result of this operation
     */
    public int getEstimatedArrivalMinutes() {
        return estimatedArrivalMinutes;
    }

    /**
     * Checks whether available.
     *
     * @return the result of this operation
     */
    public boolean isAvailable() {
        return status == DriverStatus.AVAILABLE;
    }

    /**
     * Performs the mark busy operation.
     */
    public void markBusy() {
        if (!isAvailable()) {
            throw new IllegalStateException(
                    "Only available drivers can be assigned");
        }

        status = DriverStatus.BUSY;
    }
}