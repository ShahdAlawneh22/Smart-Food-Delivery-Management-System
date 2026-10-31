package com.delivery.service;

import java.util.List;
import java.util.Optional;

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

}