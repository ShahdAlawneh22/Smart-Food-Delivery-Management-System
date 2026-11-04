package com.delivery.domain;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import org.junit.jupiter.api.Test;

class OrderTypeRulesTest {

    private Clock fixedClock() {
        Clock clock = mock(Clock.class);
        when(clock.getZone()).thenReturn(ZoneOffset.UTC);
        when(clock.instant()).thenReturn(
                Instant.parse("2026-11-04T12:00:00Z"));
        return clock;
    }

    private List<OrderItem> items() {
        MenuItem menuItem = new MenuItem(1, 1, "Soup", 4.00, true);
        return List.of(new OrderItem(menuItem, 2));
    }

    @Test
    void standardOrderUsesNormalDeliveryAndNoExtraCharge() {
        StandardOrder order = new StandardOrder(1, 1, items());

        assertEquals(OrderType.STANDARD, order.getOrderType());
        assertEquals(BigDecimal.ZERO, order.getExpressFee());
        assertNull(order.getScheduledDeliveryTime());
    }

    @Test
    void expressOrderRequiresAndKeepsPositiveCharge() {
        ExpressOrder order = new ExpressOrder(
                1, 1, items(), new BigDecimal("7.50"));

        assertEquals(OrderType.EXPRESS, order.getOrderType());
        assertEquals(new BigDecimal("7.50"), order.getExpressFee());
    }

    @Test
    void expressOrderHasConfigurablePositiveDefaultCharge() {
        ExpressOrder order = new ExpressOrder(1, 1, items());

        assertEquals(new BigDecimal("5.00"), order.getExpressFee());
    }

    @Test
    void expressOrderRejectsZeroCharge() {
        assertThrows(IllegalArgumentException.class,
                () -> new ExpressOrder(
                        1, 1, items(), BigDecimal.ZERO));
    }

    @Test
    void scheduledOrderAcceptsFutureTimeUsingInjectedClock() {
        Clock clock = fixedClock();
        LocalDateTime future = LocalDateTime.now(clock).plusHours(2);
        ScheduledOrder order = new ScheduledOrder(
                1, 1, items(), future, clock);

        assertEquals(OrderType.SCHEDULED, order.getOrderType());
        assertEquals(future, order.getScheduledDeliveryTime());
    }

    @Test
    void scheduledOrderRejectsCurrentOrPastTime() {
        Clock clock = fixedClock();
        LocalDateTime now = LocalDateTime.now(clock);

        assertThrows(IllegalArgumentException.class,
                () -> new ScheduledOrder(1, 1, items(), now, clock));
        assertThrows(IllegalArgumentException.class,
                () -> new ScheduledOrder(
                        1, 1, items(), now.minusMinutes(1), clock));
    }

    @Test
    void scheduledOrderRejectsNullTime() {
        assertThrows(NullPointerException.class,
                () -> new ScheduledOrder(
                        1, 1, items(), null, fixedClock()));
    }
}
