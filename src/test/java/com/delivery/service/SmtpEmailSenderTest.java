
package com.delivery.service;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SmtpEmailSenderTest {

    private SmtpEmailSender sender;

    @BeforeEach
    void setUp() {
        sender = new SmtpEmailSender();
    }

    @Test
    void testNullRecipientIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> sender.sendEmail(
                        null,
                        "Order confirmed",
                        "Your order has been confirmed."
                )
        );
    }

    @Test
    void testEmptyRecipientIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> sender.sendEmail(
                        "",
                        "Order confirmed",
                        "Your order has been confirmed."
                )
        );
    }

    @Test
    void testWhitespaceRecipientIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> sender.sendEmail(
                        "   ",
                        "Order confirmed",
                        "Your order has been confirmed."
                )
        );
    }

    @Test
    void testNullSubjectIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> sender.sendEmail(
                        "test@example.com",
                        null,
                        "Your order has been confirmed."
                )
        );
    }

    @Test
    void testEmptySubjectIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> sender.sendEmail(
                        "test@example.com",
                        "",
                        "Your order has been confirmed."
                )
        );
    }

    @Test
    void testWhitespaceSubjectIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> sender.sendEmail(
                        "test@example.com",
                        "    ",
                        "Your order has been confirmed."
                )
        );
    }

    @Test
    void testNullBodyIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> sender.sendEmail(
                        "test@example.com",
                        "Order confirmed",
                        null
                )
        );
    }

    @Test
    void testEmptyBodyIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> sender.sendEmail(
                        "test@example.com",
                        "Order confirmed",
                        ""
                )
        );
    }

    @Test
    void testWhitespaceBodyIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> sender.sendEmail(
                        "test@example.com",
                        "Order confirmed",
                        "     "
                )
        );
    }

    @Test
    void testMissingSmtpConfigurationIsRejected() {

        String[] names = {
                "SMTP_HOST",
                "SMTP_PORT",
                "SMTP_USERNAME",
                "SMTP_PASSWORD"
        };

        boolean missingVariable = false;

        for (String name : names) {
            String value = System.getenv(name);

            if (value == null || value.isBlank()) {
                missingVariable = true;
                break;
            }
        }

        if (missingVariable) {

            IllegalStateException exception =
                    assertThrows(
                            IllegalStateException.class,
                            () -> sender.sendEmail(
                                    "test@example.com",
                                    "Order confirmed",
                                    "Test message"
                            )
                    );

            assertEquals(
                    "SMTP environment variables are missing",
                    exception.getMessage()
            );
        }

        // Never attempt SMTP delivery when configuration exists.
    }
}
