package com.delivery.service;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.delivery.domain.Driver;

public class NearestDriverStrategy implements DriverSelectionStrategy {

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