package com.delivery.domain;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/** An order that pays an additional express delivery charge. */
public class ExpressOrder extends Order {
    /** Configurable project default for the express delivery charge. */
    public static final BigDecimal DEFAULT_EXPRESS_FEE = new BigDecimal("5.00");
    private final BigDecimal expressFee;

    /** Creates an express order with the project default charge.
     * @param customerId customer identifier @param restaurantId restaurant identifier @param items order items */
    public ExpressOrder(int customerId, int restaurantId, List<OrderItem> items) {
        this(customerId, restaurantId, items, DEFAULT_EXPRESS_FEE);
    }

    /** Creates an express order with an explicit charge.
     * @param customerId customer identifier @param restaurantId restaurant identifier @param items order items @param expressFee additional delivery charge */
    public ExpressOrder(int customerId, int restaurantId, List<OrderItem> items, BigDecimal expressFee) {
        super(customerId, restaurantId, items);
        this.expressFee = Objects.requireNonNull(expressFee, "Express fee cannot be null");
        if (expressFee.signum() <= 0) {
            throw new IllegalArgumentException("Express fee must be positive");
        }
    }

    /** Returns the express order type. @return {@link OrderType#EXPRESS} */
    @Override
    public OrderType getOrderType() { return OrderType.EXPRESS; }

    /** Returns the additional delivery charge. @return express fee */
    @Override
    public BigDecimal getExpressFee() { return expressFee; }
}
