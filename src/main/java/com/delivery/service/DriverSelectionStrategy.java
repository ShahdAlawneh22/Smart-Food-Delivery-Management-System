package com.delivery.service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.delivery.domain.DeliveryRequirements;
import com.delivery.domain.Driver;

/**
 * Defines the contract for driver selection strategy operations.
 */
public interface DriverSelectionStrategy {

    /**
     * Performs the select driver operation.
     *
     * @param drivers the drivers value
     * @return the result of this operation
     */
    Optional<Driver> selectDriver(List<Driver> drivers);

    /**
     * Selects an available driver that can satisfy type-specific requirements.
     *
     * @param drivers candidate drivers
     * @param requirements route distance and item count
     * @return the best eligible driver, if one exists
     */
    default Optional<Driver> selectDriver(
            List<Driver> drivers,
            DeliveryRequirements requirements) {
        Objects.requireNonNull(drivers, "Drivers list cannot be null");
        Objects.requireNonNull(requirements, "Requirements cannot be null");
        List<Driver> eligible = drivers.stream()
                .filter(Objects::nonNull)
                .filter(Driver::isAvailable)
                .filter(driver -> driver.canServe(requirements))
                .toList();
        return selectDriver(eligible);
    }

}