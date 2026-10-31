
package com.delivery.service;

import java.sql.SQLException;
import java.util.Objects;

import com.delivery.persistence.UserRepository;

/**
 * Provides the email notification observer component of the Smart Food Delivery Management System.
 */
public class EmailNotificationObserver implements OrderObserver {

    private final UserRepository userRepository;
    private final EmailSender emailSender;

    /**
     * Creates a email notification observer instance.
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

            String message = switch (eventType) {

                case "ORDER_PLACED" ->
                    "Your order #" + orderId
                    + " has been placed successfully.";

                case "PENDING" ->
                    "Your order #" + orderId
                    + " is pending confirmation.";

                case "PREPARING" ->
                    "Your order #" + orderId
                    + " is being prepared.";

                case "READY" ->
                    "Your order #" + orderId
                    + " is ready.";

                case "DRIVER_ASSIGNED" ->
                    "A delivery driver has been assigned to order #"
                    + orderId + ".";

                case "OUT_FOR_DELIVERY" ->
                    "Your order #" + orderId
                    + " is on its way.";

                case "DELIVERED" ->
                    "Your order #" + orderId
                    + " has been delivered.";

                case "CANCELLED" ->
                    "Your order #" + orderId
                    + " has been cancelled.";

                default ->
                    "Your order #" + orderId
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
