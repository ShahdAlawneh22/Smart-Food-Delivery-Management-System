package com.delivery.service;

import java.util.List;
import java.util.Optional;

import com.delivery.domain.Driver;

public interface DriverSelectionStrategy {

    Optional<Driver> selectDriver(List<Driver> drivers);

}