package com.delivery.domain;

import java.math.BigDecimal;
import java.util.Objects;

/** Electric vehicle driver whose battery range must cover the delivery route. */
public class ElectricVehicleDriver extends Driver {
    private final BigDecimal batteryRangeKm;

    /** Creates an electric vehicle driver with its current available range.
     * @param id driver identifier @param name driver name @param status availability @param distanceKm distance from restaurant @param estimatedArrivalMinutes arrival estimate @param batteryRangeKm remaining range on current battery */
    public ElectricVehicleDriver(int id, String name, DriverStatus status, double distanceKm,
            int estimatedArrivalMinutes, BigDecimal batteryRangeKm) {
        super(id, name, status, distanceKm, estimatedArrivalMinutes);
        this.batteryRangeKm = Objects.requireNonNull(
                batteryRangeKm, "Battery range cannot be null");
        if (batteryRangeKm.signum() < 0) {
            throw new IllegalArgumentException("Battery range cannot be negative");
        }
    }

    /** Returns this vehicle type. @return electric vehicle */
    @Override
    public DriverType getType() { return DriverType.ELECTRIC_VEHICLE; }

    /** Checks that the remaining battery range covers the route.
     * @param requirements requested delivery @return true when battery range is sufficient */
    @Override
    public boolean canServe(DeliveryRequirements requirements) {
        Objects.requireNonNull(requirements, "Requirements cannot be null");
        return batteryRangeKm.compareTo(requirements.getDeliveryDistanceKm()) >= 0;
    }

    /** Returns the remaining battery range. @return range in kilometers */
    public BigDecimal getBatteryRangeKm() { return batteryRangeKm; }
}
