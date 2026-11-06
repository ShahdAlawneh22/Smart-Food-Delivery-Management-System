
package com.delivery.service;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class NotificationConfigurationTest {

    @Test
    void testCreateEmailPublisherReturnsValidPublisher() {

        OrderEventPublisher publisher =
                NotificationConfiguration.createEmailPublisher();

        assertNotNull(publisher);

        assertInstanceOf(
                OrderEventPublisher.class,
                publisher
        );
    }

    @Test
    void testCreateEmailPublisherReturnsNewInstanceEachTime() {

        OrderEventPublisher first =
                NotificationConfiguration.createEmailPublisher();

        OrderEventPublisher second =
                NotificationConfiguration.createEmailPublisher();

        assertNotNull(first);
        assertNotNull(second);

        assertNotSame(first, second);
    }
}
