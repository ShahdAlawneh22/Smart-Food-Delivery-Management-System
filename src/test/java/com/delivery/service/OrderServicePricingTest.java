
package com.delivery.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.delivery.domain.MenuItem;
import com.delivery.domain.Order;
import com.delivery.domain.OrderItem;
import com.delivery.persistence.DeliveryPolicy;
import com.delivery.persistence.OrderRepository;
import com.delivery.persistence.RestaurantRepository;

class OrderServicePricingTest {

    private static final String ZONE = "Nablus";

    private static final String ADDRESS =
            "Rafidia Street, Building 12";

    private OrderRepository orderRepository;
    private RestaurantRepository restaurantRepository;
    private OrderEventPublisher eventPublisher;
    private OrderService service;

    @BeforeEach
    void setUp() throws SQLException {

        orderRepository = mock(OrderRepository.class);
        restaurantRepository = mock(RestaurantRepository.class);
        eventPublisher = mock(OrderEventPublisher.class);

        service = new OrderService(
                orderRepository,
                restaurantRepository,
                eventPublisher
        );

        when(restaurantRepository.getDeliveryPolicy(1))
                .thenReturn(new DeliveryPolicy(
                        ZONE,
                        new BigDecimal("5.00")
                ));
    }

    private Order validOrder() {

        MenuItem item = new MenuItem(
                1,
                1,
                "Pizza",
                5.00,
                true
        );

        return new Order(
                1,
                1,
                1,
                List.of(new OrderItem(item, 2))
        );
    }

    @Test
    void testCreateOrderWithDeliveryDistance()
            throws SQLException {

        Order order = validOrder();
        BigDecimal distance = new BigDecimal("3.00");

        when(orderRepository.saveOrder(
                eq(order),
                eq(ZONE),
                eq(ADDRESS),
                eq(distance),
                any(BigDecimal.class)
        )).thenReturn(101);

        int result = service.createOrder(
                order,
                ZONE,
                ADDRESS,
                distance
        );

        assertEquals(101, result);

        BigDecimal expectedFee =
                new DeliveryCostService()
                        .calculateDeliveryFee(distance);

        verify(orderRepository).saveOrder(
                order,
                ZONE,
                ADDRESS,
                distance,
                expectedFee
        );

        verify(eventPublisher).publishEvent(
                101, 1, "ORDER_PLACED"
        );
    }

    @Test
    void testCreateOrderWithDynamicPricing()
            throws SQLException {

        Order order = validOrder();

        BigDecimal distance = new BigDecimal("4.00");

        PricingStrategy strategy =
                new PromotionalPricingStrategy();

        when(orderRepository.saveOrder(
                eq(order),
                eq(ZONE),
                eq(ADDRESS),
                eq(distance),
                any(BigDecimal.class),
                any(BigDecimal.class)
        )).thenReturn(102);

        int result = service.createOrder(
                order,
                ZONE,
                ADDRESS,
                distance,
                strategy
        );

        assertEquals(102, result);

        BigDecimal expectedFee =
                new DeliveryCostService()
                        .calculateDeliveryFee(distance);

        BigDecimal expectedFoodTotal =
                new PricingService().calculateFoodPrice(
                        BigDecimal.valueOf(order.getTotal()),
                        strategy
                );

        verify(orderRepository).saveOrder(
                order,
                ZONE,
                ADDRESS,
                distance,
                expectedFee,
                expectedFoodTotal
        );

        verify(eventPublisher).publishEvent(
                102, 1, "ORDER_PLACED"
        );
    }

    @Test
    void testNullDistanceRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.createOrder(
                        validOrder(),
                        ZONE,
                        ADDRESS,
                        (BigDecimal) null
                )
        );

        verifyNoInteractions(orderRepository);
    }

    @Test
    void testNegativeDistanceRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.createOrder(
                        validOrder(),
                        ZONE,
                        ADDRESS,
                        new BigDecimal("-1")
                )
        );

        verifyNoInteractions(orderRepository);
    }

    @Test
    void testNullPricingStrategyRejected() {

        assertThrows(
                NullPointerException.class,
                () -> service.createOrder(
                        validOrder(),
                        ZONE,
                        ADDRESS,
                        new BigDecimal("3"),
                        (PricingStrategy) null
                )
        );

        verifyNoInteractions(orderRepository);
    }

    @Test
    void testInvalidDeliveryZonePreventsSaving()
            throws SQLException {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.createOrder(
                        validOrder(),
                        "Ramallah",
                        ADDRESS,
                        new BigDecimal("3"),
                        new NormalPricingStrategy()
                )
        );

        verifyNoInteractions(orderRepository);
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void testDatabaseFailureIsWrapped()
            throws SQLException {

        Order order = validOrder();

        when(orderRepository.saveOrder(
                eq(order),
                eq(ZONE),
                eq(ADDRESS),
                any(BigDecimal.class),
                any(BigDecimal.class),
                any(BigDecimal.class)
        )).thenThrow(new SQLException("Database failure"));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> service.createOrder(
                        order,
                        ZONE,
                        ADDRESS,
                        new BigDecimal("3"),
                        new NormalPricingStrategy()
                )
        );

        assertInstanceOf(
                SQLException.class,
                exception.getCause()
        );

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void testNoNotificationWhenOrderNotSaved()
            throws SQLException {

        Order order = validOrder();

        when(orderRepository.saveOrder(
                eq(order),
                eq(ZONE),
                eq(ADDRESS),
                any(BigDecimal.class),
                any(BigDecimal.class)
        )).thenReturn(0);

        int result = service.createOrder(
                order,
                ZONE,
                ADDRESS,
                new BigDecimal("3")
        );

        assertEquals(0, result);

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void testNotificationFailureDoesNotRejectOrder()
            throws SQLException {

        Order order = validOrder();

        when(orderRepository.saveOrder(
                eq(order),
                eq(ZONE),
                eq(ADDRESS),
                any(BigDecimal.class),
                any(BigDecimal.class),
                any(BigDecimal.class)
        )).thenReturn(105);

        doThrow(new IllegalStateException("Mock notification failure"))
                .when(eventPublisher)
                .publishEvent(105, 1, "ORDER_PLACED");

        int result = service.createOrder(
                order,
                ZONE,
                ADDRESS,
                new BigDecimal("2"),
                new NormalPricingStrategy()
        );

        assertEquals(105, result);
    }

    @Test
    void testNullOrderRejectedForDynamicPricing() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.createOrder(
                        null,
                        ZONE,
                        ADDRESS,
                        new BigDecimal("3"),
                        new NormalPricingStrategy()
                )
        );

        verifyNoInteractions(orderRepository);
    }
}
