package com.delivery.service;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.delivery.domain.Driver;

/**
 * Provides the fastest driver strategy component of the Smart Food Delivery Management System.
 */
public class FastestDriverStrategy implements DriverSelectionStrategy {

    /**
     * Creates a FastestDriverStrategy instance.
     */
    public FastestDriverStrategy() {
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
                        .comparingInt(Driver::getEstimatedArrivalMinutes)
                        .thenComparingInt(Driver::getId));
    }
}