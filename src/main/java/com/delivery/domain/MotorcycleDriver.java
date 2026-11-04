package com.delivery.domain;

import java.math.BigDecimal;
import java.util.Objects;

/** Driver whose motorcycle serves routes up to its configured medium-distance limit. */
public class MotorcycleDriver extends Driver {
    private final BigDecimal maximumDeliveryDistanceKm;

    /** Creates a motorcycle driver with an explicit route limit.
     * @param id driver identifier @param name driver name @param status availability @param distanceKm distance from restaurant @param estimatedArrivalMinutes arrival estimate @param maximumDeliveryDistanceKm maximum route distance */
    public MotorcycleDriver(int id, String name, DriverStatus status, double distanceKm,
            int estimatedArrivalMinutes, BigDecimal maximumDeliveryDistanceKm) {
        super(id, name, status, distanceKm, estimatedArrivalMinutes);
        this.maximumDeliveryDistanceKm = Objects.requireNonNull(
                maximumDeliveryDistanceKm, "Motorcycle distance limit cannot be null");
        if (maximumDeliveryDistanceKm.signum() <= 0) {
            throw new IllegalArgumentException("Motorcycle distance limit must be positive");
        }
    }

    /** Returns this vehicle type. @return motorcycle */
    @Override
    public DriverType getType() { return DriverType.MOTORCYCLE; }

    /** Checks the configured route limit. @param requirements requested delivery @return true when the distance is within the limit */
    @Override
    public boolean canServe(DeliveryRequirements requirements) {
        Objects.requireNonNull(requirements, "Requirements cannot be null");
        return requirements.getDeliveryDistanceKm().compareTo(maximumDeliveryDistanceKm) <= 0;
    }

    /** Returns the configured distance limit. @return maximum route distance */
    public BigDecimal getMaximumDeliveryDistanceKm() { return maximumDeliveryDistanceKm; }
}
