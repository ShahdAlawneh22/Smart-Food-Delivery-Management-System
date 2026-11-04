package com.delivery.domain;

import java.util.Objects;

/** Driver whose car supports orders up to a configured item capacity. */
public class CarDriver extends Driver {
    private final int maximumOrderItems;

    /** Creates a car driver with an explicit order capacity.
     * @param id driver identifier @param name driver name @param status availability @param distanceKm distance from restaurant @param estimatedArrivalMinutes arrival estimate @param maximumOrderItems maximum total item quantity */
    public CarDriver(int id, String name, DriverStatus status, double distanceKm,
            int estimatedArrivalMinutes, int maximumOrderItems) {
        super(id, name, status, distanceKm, estimatedArrivalMinutes);
        if (maximumOrderItems <= 0) {
            throw new IllegalArgumentException("Car item capacity must be positive");
        }
        this.maximumOrderItems = maximumOrderItems;
    }

    /** Returns this vehicle type. @return car */
    @Override
    public DriverType getType() { return DriverType.CAR; }

    /** Checks the car's item capacity. @param requirements requested delivery @return true when the item count fits */
    @Override
    public boolean canServe(DeliveryRequirements requirements) {
        Objects.requireNonNull(requirements, "Requirements cannot be null");
        return requirements.getItemCount() <= maximumOrderItems;
    }

    /** Returns the configured item capacity. @return maximum item quantity */
    public int getMaximumOrderItems() { return maximumOrderItems; }
}
