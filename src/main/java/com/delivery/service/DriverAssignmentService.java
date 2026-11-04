
package com.delivery.service;

import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.delivery.domain.DeliveryRequirements;
import com.delivery.domain.Driver;
import com.delivery.persistence.DriverRepository;
import com.delivery.persistence.OrderRepository;

/**
 * Provides driver assignment functionality for customer orders.
 *
 * <p>This service retrieves available drivers and uses a
 * {@link DriverSelectionStrategy} to select an eligible driver.
 * The selection algorithm can be changed using the Strategy
 * design pattern.</p>
 *
 * <p>After a successful database assignment, the service publishes
 * a DRIVER_ASSIGNED event using {@link OrderEventPublisher}.
 * Registered observers can then notify the customer, for example
 * by sending an email.</p>
 *
 * <p>Driver assignment is performed through the persistence layer.
 * Notification failures are logged without reversing a successful
 * driver assignment.</p>
 *
 * @see DriverSelectionStrategy
 * @see OrderEventPublisher
 * @see DriverRepository
 * @see OrderRepository
 */
public class DriverAssignmentService {

    private final DriverRepository driverRepository;

    private final OrderRepository orderRepository;

    private final OrderEventPublisher eventPublisher;

    /**
     * Creates a driver assignment service with default repositories
     * and an empty order event publisher.
     *
     * <p>This constructor is intended for basic usage.
     * Email notifications require a publisher with a registered
     * email observer.</p>
     */
    public DriverAssignmentService() {

        this(
                new DriverRepository(),
                new OrderRepository(),
                new OrderEventPublisher()
        );

    }

    /**
     * Creates a driver assignment service using the specified
     * repositories and a new order event publisher.
     *
     * <p>This constructor is retained for compatibility with
     * existing tests and application code.</p>
     *
     * @param driverRepository repository used to retrieve
     *                         available drivers
     * @param orderRepository repository used to assign
     *                        drivers to orders
     * @throws NullPointerException if either repository is null
     */
    public DriverAssignmentService(
            DriverRepository driverRepository,
            OrderRepository orderRepository) {

        this(
                driverRepository,
                orderRepository,
                new OrderEventPublisher()
        );

    }

    /**
     * Creates a driver assignment service with repositories
     * and a configurable event publisher.
     *
     * <p>The supplied publisher supports the Observer design
     * pattern and can be shared with other order services.</p>
     *
     * @param driverRepository repository used to retrieve
     *                         available drivers
     * @param orderRepository repository used to manage
     *                        order assignments
     * @param eventPublisher publisher used to notify observers
     *                       after successful assignments
     * @throws NullPointerException if any argument is null
     */
    public DriverAssignmentService(
            DriverRepository driverRepository,
            OrderRepository orderRepository,
            OrderEventPublisher eventPublisher) {

        this.driverRepository = Objects.requireNonNull(
                driverRepository, "DriverRepository cannot be null");

        this.orderRepository = Objects.requireNonNull(
                orderRepository, "OrderRepository cannot be null");

        this.eventPublisher = Objects.requireNonNull(
                eventPublisher, "OrderEventPublisher cannot be null");

    }

    /**
     * Assigns an available driver to the specified order.
     *
     * <p>The method retrieves available drivers, applies the
     * provided selection strategy, and verifies that the selected
     * driver is eligible. The assignment is then saved through
     * the order repository.</p>
     *
     * <p>After a successful assignment, the service looks up the
     * customer ID and publishes a DRIVER_ASSIGNED event.
     * Notification errors are logged but do not cause the
     * completed assignment to fail.</p>
     *
     * @param orderId the positive ID of the order
     * @param strategy the strategy used to select a driver
     * @return the ID of the driver assigned to the order
     * @throws IllegalArgumentException if orderId is not positive
     * @throws NullPointerException if strategy is null
     * @throws IllegalStateException if no available driver exists,
     *         the selected driver is not eligible, the assignment
     *         fails, or a database operation fails
     */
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

            DeliveryRequirements requirements =
                    orderRepository.findDeliveryRequirements(orderId);

            Optional<Driver> selected = requirements == null
                    ? strategy.selectDriver(availableDrivers)
                    : strategy.selectDriver(
                            availableDrivers, requirements);

            if (selected.isEmpty()
                    || !selected.get().isAvailable()
                    || availableDrivers.stream().noneMatch(
                            d -> d.getId() == selected.get().getId())
                    || (requirements != null
                            && !selected.get().canServe(requirements))) {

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

            // Notify observers after successful assignment
            try {

                int customerId =
                        orderRepository.findCustomerIdByOrderId(orderId);

                if (customerId > 0) {

                    eventPublisher.publishEvent(
                            orderId,
                            customerId,
                            "DRIVER_ASSIGNED"
                    );

                }

            } catch (SQLException | RuntimeException e) {

                System.err.println(
                        "Driver assignment notification failed: "
                        + e.getMessage()
                );

            }

            return selected.get().getId();

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Unable to assign driver in database", e);

        }

    }

}
