package com.delivery.service;

import java.math.BigDecimal;

import java.sql.SQLException;

import java.util.Objects;

import com.delivery.domain.Order;

import com.delivery.persistence.DeliveryPolicy;

import com.delivery.persistence.OrderRepository;

import com.delivery.persistence.RestaurantRepository;

/**

 * Manages customer order creation, cancellation, delivery

 * validation, distance-based delivery fees, and dynamic pricing.

 *

 * <p>Order creation events are published after a successful

 * database save. Notification failures do not reverse the order.</p>

 */

public class OrderService {

    /** Event published after a new order is saved successfully. */
    private static final String ORDER_PLACED_EVENT = "ORDER_PLACED";

    private final OrderRepository orderRepository;

    private final RestaurantRepository restaurantRepository;

    private final OrderEventPublisher eventPublisher;

    /**

     * Creates an order service with default dependencies.

     */

    public OrderService() {

        this(

                new OrderRepository(),

                new RestaurantRepository(),

                new OrderEventPublisher()

        );

    }

    /**

     * Creates an order service with a custom order repository.

     *

     * @param orderRepository order persistence dependency

     */

    public OrderService(OrderRepository orderRepository) {

        this(

                orderRepository,

                new RestaurantRepository(),

                new OrderEventPublisher()

        );

    }

    /**

     * Creates an order service with custom repositories.

     *

     * @param orderRepository order persistence dependency

     * @param restaurantRepository restaurant persistence dependency

     */

    public OrderService(

            OrderRepository orderRepository,

            RestaurantRepository restaurantRepository) {

        this(

                orderRepository,

                restaurantRepository,

                new OrderEventPublisher()

        );

    }

    /**

     * Creates an order service with injectable dependencies.

     *

     * @param orderRepository order persistence dependency

     * @param restaurantRepository restaurant persistence dependency

     * @param eventPublisher publisher for order events

     */

    public OrderService(

            OrderRepository orderRepository,

            RestaurantRepository restaurantRepository,

            OrderEventPublisher eventPublisher) {

        this.orderRepository = Objects.requireNonNull(

                orderRepository,

                "OrderRepository cannot be null"

        );

        this.restaurantRepository = Objects.requireNonNull(

                restaurantRepository,

                "RestaurantRepository cannot be null"

        );

        this.eventPublisher = Objects.requireNonNull(

                eventPublisher,

                "OrderEventPublisher cannot be null"

        );

    }

    /**

     * Cancels a customer's own pending order.

     *

     * @param orderId identifier of the order

     * @param customerId identifier of the customer

     * @return true if the order was cancelled

     * @throws IllegalArgumentException if an ID is invalid

     * @throws IllegalStateException if database access fails

     */

    public boolean cancelOrder(int orderId, int customerId) {

        if (orderId <= 0) {

            throw new IllegalArgumentException(

                    "Order ID must be positive"

            );

        }

        if (customerId <= 0) {

            throw new IllegalArgumentException(

                    "Customer ID must be positive"

            );

        }

        try {

            boolean cancelled = orderRepository.cancelOrder(

                    orderId, customerId

            );

            if (cancelled) {

                publishSafely(orderId, customerId, "CANCELLED");

            }

            return cancelled;

        } catch (SQLException e) {

            throw new IllegalStateException(

                    "Unable to cancel order in database", e

            );

        }

    }

    /**

     * Validates the restaurant delivery policy for an order.

     *

     * <p>The minimum order value is checked against the

     * original food subtotal, before delivery fees and

     * dynamic pricing adjustments.</p>

     *

     * @param order order being validated

     * @param deliveryZone requested delivery zone

     * @param deliveryAddress requested delivery address

     * @param policy restaurant delivery policy

     * @throws IllegalArgumentException if delivery information

     *         or the order amount violates the policy

     */

    public void validateDeliveryPolicy(

            Order order,

            String deliveryZone,

            String deliveryAddress,

            DeliveryPolicy policy) {

        if (order == null) {

            throw new IllegalArgumentException(

                    "Order cannot be null"

            );

        }

        if (policy == null) {

            throw new IllegalArgumentException(

                    "Restaurant delivery policy is unavailable"

            );

        }

        if (deliveryZone == null

                || deliveryZone.trim().isEmpty()) {

            throw new IllegalArgumentException(

                    "Delivery zone cannot be empty"

            );

        }

        if (!policy.getDeliveryZone().equalsIgnoreCase(

                deliveryZone.trim())) {

            throw new IllegalArgumentException(

                    "Restaurant does not deliver to this zone"

            );

        }

        if (deliveryAddress == null

                || deliveryAddress.trim().isEmpty()) {

            throw new IllegalArgumentException(

                    "Delivery address cannot be empty"

            );

        }

        String address = deliveryAddress.trim();

        if (address.length() < 10

                || !address.contains(",")) {

            throw new IllegalArgumentException(

                    "Delivery address must include street "

                    + "and building details separated by a comma"

            );

        }

        String[] parts = address.split(",");

        if (parts.length < 2

                || parts[0].trim().isEmpty()

                || parts[1].trim().isEmpty()) {

            throw new IllegalArgumentException(

                    "Invalid delivery address"

            );

        }

        BigDecimal total = BigDecimal.valueOf(

                order.getTotal()

        );

        if (total.compareTo(

                policy.getMinimumOrderValue()) < 0) {

            throw new IllegalArgumentException(

                    "Order total is below the minimum order value"

            );

        }

    }

    /**

     * Creates an order using the original food subtotal.

     *

     * <p>This method is retained for compatibility with

     * earlier sprints.</p>

     *

     * @param order order to create

     * @param deliveryZone requested delivery zone

     * @param deliveryAddress requested delivery address

     * @return generated order ID

     * @throws IllegalArgumentException if input is invalid

     * @throws IllegalStateException if database access fails

     */

    public int createOrder(

            Order order,

            String deliveryZone,

            String deliveryAddress) {

        if (order == null) {

            throw new IllegalArgumentException(

                    "Order cannot be null"

            );

        }

        if (order.getItems().isEmpty()) {

            throw new IllegalArgumentException(

                    "Order must contain at least one item"

            );

        }

        try {

            DeliveryPolicy policy =

                    restaurantRepository.getDeliveryPolicy(

                            order.getRestaurantId()

                    );

            validateDeliveryPolicy(

                    order,

                    deliveryZone,

                    deliveryAddress,

                    policy

            );

            int savedOrderId = orderRepository.saveOrder(

                    order,

                    deliveryZone.trim(),

                    deliveryAddress.trim()

            );

            if (savedOrderId > 0) {

                publishSafely(

                        savedOrderId,

                        order.getCustomerId(),

                        ORDER_PLACED_EVENT

                );

            }

            return savedOrderId;

        } catch (SQLException e) {

            throw new IllegalStateException(

                    "Unable to create order in database", e

            );

        }

    }

    /**

     * Creates an order with a distance-based delivery fee.

     *

     * <p>This overload preserves Sprint 4 US4.2 behavior

     * without applying dynamic pricing.</p>

     *

     * @param order order to create

     * @param deliveryZone requested delivery zone

     * @param deliveryAddress requested delivery address

     * @param distanceKm delivery distance in kilometers

     * @return generated order ID

     * @throws IllegalArgumentException if input is invalid

     * @throws IllegalStateException if database access fails

     */

    public int createOrder(

            Order order,

            String deliveryZone,

            String deliveryAddress,

            BigDecimal distanceKm) {

        if (order == null) {

            throw new IllegalArgumentException(

                    "Order cannot be null"

            );

        }

        if (distanceKm == null

                || distanceKm.signum() < 0) {

            throw new IllegalArgumentException(

                    "Delivery distance cannot be negative or null"

            );

        }

        try {

            DeliveryPolicy policy =

                    restaurantRepository.getDeliveryPolicy(

                            order.getRestaurantId()

                    );

            validateDeliveryPolicy(

                    order,

                    deliveryZone,

                    deliveryAddress,

                    policy

            );

            DeliveryCostService deliveryCostService =

                    new DeliveryCostService();

            BigDecimal deliveryFee =

                    deliveryCostService.calculateDeliveryFee(

                            distanceKm

                    );

            int savedOrderId = orderRepository.saveOrder(

                    order,

                    deliveryZone.trim(),

                    deliveryAddress.trim(),

                    distanceKm,

                    deliveryFee

            );

            if (savedOrderId > 0) {

                publishSafely(

                        savedOrderId,

                        order.getCustomerId(),

                        ORDER_PLACED_EVENT

                );

            }

            return savedOrderId;

        } catch (SQLException e) {

            throw new IllegalStateException(

                    "Unable to create order in database", e

            );

        }

    }

    /**

     * Creates an order using a selected dynamic pricing strategy.

     *

     * <p>The strategy adjusts the food subtotal. Delivery fees

     * are calculated separately and added to the adjusted

     * food amount in the repository.</p>

     *

     * @param order customer order

     * @param deliveryZone selected delivery zone

     * @param deliveryAddress delivery address

     * @param distanceKm delivery distance in kilometers

     * @param pricingStrategy selected dynamic pricing strategy

     * @return generated order ID

     * @throws IllegalArgumentException if order or distance

     *         information is invalid

     * @throws NullPointerException if pricingStrategy is null

     * @throws IllegalStateException if saving the order fails

     */

    public int createOrder(

            Order order,

            String deliveryZone,

            String deliveryAddress,

            BigDecimal distanceKm,

            PricingStrategy pricingStrategy) {

        if (order == null) {

            throw new IllegalArgumentException(

                    "Order cannot be null"

            );

        }

        if (distanceKm == null

                || distanceKm.signum() < 0) {

            throw new IllegalArgumentException(

                    "Delivery distance cannot be negative or null"

            );

        }

        Objects.requireNonNull(

                pricingStrategy,

                "Pricing strategy cannot be null"

        );

        try {

            DeliveryPolicy policy =

                    restaurantRepository.getDeliveryPolicy(

                            order.getRestaurantId()

                    );

            validateDeliveryPolicy(

                    order,

                    deliveryZone,

                    deliveryAddress,

                    policy

            );

            PricingService pricingService =

                    new PricingService();

            BigDecimal foodSubtotal =

                    BigDecimal.valueOf(order.getTotal());

            BigDecimal adjustedFoodTotal =

                    pricingService.calculateFoodPrice(

                            foodSubtotal,

                            pricingStrategy

                    );

            DeliveryCostService deliveryCostService =

                    new DeliveryCostService();

            BigDecimal deliveryFee =

                    deliveryCostService.calculateDeliveryFee(

                            distanceKm

                    );

            int savedOrderId = orderRepository.saveOrder(

                    order,

                    deliveryZone.trim(),

                    deliveryAddress.trim(),

                    distanceKm,

                    deliveryFee,

                    adjustedFoodTotal

            );

            if (savedOrderId > 0) {

                publishSafely(

                        savedOrderId,

                        order.getCustomerId(),

                        ORDER_PLACED_EVENT

                );

            }

            return savedOrderId;

        } catch (SQLException e) {

            throw new IllegalStateException(

                    "Unable to create order in database", e

            );

        }

    }

    /**

     * Publishes an order event without interrupting the

     * completed database operation if notification fails.

     *

     * @param orderId order identifier

     * @param customerId customer identifier

     * @param eventType event name

     */

    private void publishSafely(

            int orderId,

            int customerId,

            String eventType) {

        try {

            eventPublisher.publishEvent(

                    orderId,

                    customerId,

                    eventType

            );

        } catch (RuntimeException e) {

            System.err.println(

                    "Order notification failed: "

                    + e.getMessage()

            );

        }

    }

}
