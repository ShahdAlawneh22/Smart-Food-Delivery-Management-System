
package com.delivery.service;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

class ConsoleNotificationServiceTest {

    private final ConsoleNotificationService service =
            new ConsoleNotificationService();

    @Test
    void testValidNotificationIsPrinted() {

        PrintStream originalOut = System.out;
        ByteArrayOutputStream output =
                new ByteArrayOutputStream();

        try {
            System.setOut(new PrintStream(
                    output, true, StandardCharsets.UTF_8
            ));

            service.notifyCustomer(
                    5,
                    "Order delivered"
            );

        } finally {
            System.setOut(originalOut);
        }

        String result =
                output.toString(StandardCharsets.UTF_8);

        assertTrue(
                result.contains("[NOTIFICATION]")
        );

        assertTrue(
                result.contains("Customer ID: 5")
        );

        assertTrue(
                result.contains("Message: Order delivered")
        );
    }

    @Test
    void testNotificationMessageIsTrimmed() {

        PrintStream originalOut = System.out;
        ByteArrayOutputStream output =
                new ByteArrayOutputStream();

        try {
            System.setOut(new PrintStream(
                    output, true, StandardCharsets.UTF_8
            ));

            service.notifyCustomer(
                    3,
                    "   Order confirmed   "
            );

        } finally {
            System.setOut(originalOut);
        }

        String result =
                output.toString(StandardCharsets.UTF_8);

        assertTrue(
                result.contains("Message: Order confirmed")
        );

        assertFalse(
                result.contains("Message:    Order confirmed")
        );
    }

    @Test
    void testZeroCustomerIdIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.notifyCustomer(
                        0,
                        "Order delivered"
                )
        );
    }

    @Test
    void testNegativeCustomerIdIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.notifyCustomer(
                        -5,
                        "Order delivered"
                )
        );
    }

    @Test
    void testNullMessageIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.notifyCustomer(
                        1,
                        null
                )
        );
    }

    @Test
    void testEmptyMessageIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.notifyCustomer(
                        1,
                        ""
                )
        );
    }

    @Test
    void testWhitespaceOnlyMessageIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.notifyCustomer(
                        1,
                        "     "
                )
        );
    }
}
