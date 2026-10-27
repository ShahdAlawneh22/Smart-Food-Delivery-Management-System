package com.delivery.service;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.delivery.domain.Driver;

public class FastestDriverStrategy implements DriverSelectionStrategy {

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