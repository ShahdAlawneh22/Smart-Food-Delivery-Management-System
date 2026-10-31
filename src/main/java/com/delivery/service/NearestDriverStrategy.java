package com.delivery.service;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.delivery.domain.Driver;

/**
 * Provides the nearest driver strategy component of the Smart Food Delivery Management System.
 */
public class NearestDriverStrategy implements DriverSelectionStrategy {

    /**
     * Creates a NearestDriverStrategy instance.
     */
    public NearestDriverStrategy() {
    }
    /**
     * Performs the select driver operation.
     *
     * @param drivers the drivers value
     * @return the result of this operation
     */


    @Override
    public Optional<Driver> selectDriver(List<Driver> drivers) {

        Objects.requireNonNull(
                drivers,
                "Drivers list cannot be null"
        );

        return drivers.stream()
                .filter(Objects::nonNull)
                .filter(Driver::isAvailable)
                .min(Comparator
                        .comparingDouble(Driver::getDistanceKm)
                        .thenComparingInt(Driver::getId));
    }
}