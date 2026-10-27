package com.delivery.domain;

public class Driver {

    private final int id;
    private final String name;
    private DriverStatus status;
    private final double distanceKm;
    private final int estimatedArrivalMinutes;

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

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public DriverStatus getStatus() {
        return status;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public int getEstimatedArrivalMinutes() {
        return estimatedArrivalMinutes;
    }

    public boolean isAvailable() {
        return status == DriverStatus.AVAILABLE;
    }

    public void markBusy() {
        if (!isAvailable()) {
            throw new IllegalStateException(
                    "Only available drivers can be assigned");
        }

        status = DriverStatus.BUSY;
    }
}