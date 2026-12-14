
package com.delivery.service;

import java.sql.SQLException;
import java.util.Objects;

import com.delivery.persistence.UserRepository;

/**
 * Provides the email notification observer component
 * of the Smart Food Delivery Management System.
 */
public class EmailNotificationObserver implements OrderObserver {

    private static final String ORDER_PREFIX = "Your order #";

    private final UserRepository userRepository;
    private final EmailSender emailSender;

    /**
     * Creates an email notification observer instance.
     *
     * @param userRepository the user repository value
     * @param emailSender the email sender value
     */
    public EmailNotificationObserver(
            UserRepository userRepository,
            EmailSender emailSender) {

        this.userRepository = Objects.requireNonNull(
                userRepository,
                "UserRepository cannot be null"
        );

        this.emailSender = Objects.requireNonNull(
                emailSender,
                "EmailSender cannot be null"
        );
    }

    /**
     * Performs the on order event operation.
     *
     * @param orderId the order id value
     * @param customerId the customer id value
     * @param eventType the event type value
     */
    @Override
    public void onOrderEvent(
            int orderId,
            int customerId,
            String eventType) {

        if (orderId <= 0 || customerId <= 0) {
            throw new IllegalArgumentException(
                    "Order ID and Customer ID must be positive"
            );
        }

        if (eventType == null || eventType.isBlank()) {
            throw new IllegalArgumentException(
                    "Event type cannot be empty"
            );
        }

        try {
            String email =
                    userRepository.findEmailByUserId(customerId);

            if (email == null || email.isBlank()) {
                return;
            }

            String subject =
                    "Smart Food Delivery - Order Update";

            String orderReference = ORDER_PREFIX + orderId;

            String message = switch (eventType) {

                case "ORDER_PLACED" ->
                    orderReference
                    + " has been placed successfully.";

                case "PENDING" ->
                    orderReference
                    + " is pending confirmation.";

                case "PREPARING" ->
                    orderReference
                    + " is being prepared.";

                case "READY" ->
                    orderReference
                    + " is ready.";

                case "DRIVER_ASSIGNED" ->
                    "A delivery driver has been assigned to order #"
                    + orderId + ".";

                case "OUT_FOR_DELIVERY" ->
                    orderReference
                    + " is on its way.";

                case "DELIVERED" ->
                    orderReference
                    + " has been delivered.";

                case "CANCELLED" ->
                    orderReference
                    + " has been cancelled.";

                default ->
                    orderReference
                    + " has a new update: " + eventType;
            };

            emailSender.sendEmail(
                    email,
                    subject,
                    message
            );

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to load customer email", e
            );
        }
    }
}
