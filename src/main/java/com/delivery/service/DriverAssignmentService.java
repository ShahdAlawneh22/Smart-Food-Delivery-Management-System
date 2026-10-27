package com.delivery.service;

import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.delivery.domain.Driver;
import com.delivery.persistence.DriverRepository;
import com.delivery.persistence.OrderRepository;

public class DriverAssignmentService {

    private final DriverRepository driverRepository;
    private final OrderRepository orderRepository;

    public DriverAssignmentService() {
        this(new DriverRepository(), new OrderRepository());
    }

    public DriverAssignmentService(
            DriverRepository driverRepository,
            OrderRepository orderRepository) {

        this.driverRepository = Objects.requireNonNull(
                driverRepository, "DriverRepository cannot be null");

        this.orderRepository = Objects.requireNonNull(
                orderRepository, "OrderRepository cannot be null");
    }

    public int assignDriver(
            int orderId,
            DriverSelectionStrategy strategy) {

        if (orderId <= 0) {
            throw new IllegalArgumentException(
                    "Order ID must be positive");
        }

        Objects.requireNonNull(
                strategy, "Selection strategy cannot be null");

        try {
            List<Driver> availableDrivers =
                    driverRepository.findAvailableDrivers();

            if (availableDrivers.isEmpty()) {
                throw new IllegalStateException(
                        "No available drivers");
            }

            Optional<Driver> selected =
                    strategy.selectDriver(availableDrivers);

            if (selected.isEmpty()
                    || !selected.get().isAvailable()
                    || availableDrivers.stream().noneMatch(
                            d -> d.getId() == selected.get().getId())) {

                throw new IllegalStateException(
                        "No eligible driver selected");
            }

            boolean assigned = orderRepository.assignDriver(
                    orderId, selected.get().getId());

            if (!assigned) {
                throw new IllegalStateException(
                        "Driver assignment failed. "
                        + "Driver may be busy or order unavailable");
            }

            return selected.get().getId();

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to assign driver in database", e);
        }
    }
}