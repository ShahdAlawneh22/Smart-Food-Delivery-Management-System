
package com.delivery.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Objects;

import com.delivery.domain.PaymentStatus;
import com.delivery.persistence.PaymentRepository;

/**
 * Provides business operations for cash payments.
 *
 * <p>Cash payments are registered as PENDING and become
 * PAID only after cash collection is confirmed.</p>
 */
public class PaymentService {

    private final PaymentRepository paymentRepository;

    /**
     * Creates a payment service with the default repository.
     */
    public PaymentService() {
        this(new PaymentRepository());
    }

    /**
     * Creates a payment service with an injected repository.
     *
     * @param paymentRepository repository for payment operations
     * @throws NullPointerException if the repository is null
     */
    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = Objects.requireNonNull(
                paymentRepository,
                "PaymentRepository cannot be null");
    }

    /**
     * Registers a pending cash payment.
     *
     * @param orderId the order identifier
     * @param amount the expected payment amount
     * @return true if registration succeeds
     * @throws IllegalArgumentException if input is invalid
     * @throws IllegalStateException if database access fails
     */
    public boolean registerCashPayment(
            int orderId,
            BigDecimal amount) {

        if (orderId <= 0) {
            throw new IllegalArgumentException(
                    "Order ID must be positive");
        }

        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Payment amount must be positive");
        }

        try {
            return paymentRepository.registerCashPayment(
                    orderId, amount);

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to register cash payment", e);
        }
    }

    /**
     * Confirms receipt of cash for an existing payment.
     *
     * @param orderId the order identifier
     * @return true if payment becomes PAID
     * @throws IllegalArgumentException if order ID is invalid
     * @throws IllegalStateException if database access fails
     */
    public boolean confirmCashPayment(int orderId) {

        if (orderId <= 0) {
            throw new IllegalArgumentException(
                    "Order ID must be positive");
        }

        try {
            return paymentRepository.confirmCashPayment(orderId);

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to confirm cash payment", e);
        }
    }

    /**
     * Retrieves the payment status for an order.
     *
     * @param orderId the order identifier
     * @return PENDING, PAID, or null if not registered
     * @throws IllegalArgumentException if order ID is invalid
     * @throws IllegalStateException if database access fails
     */
    public PaymentStatus getPaymentStatus(int orderId) {

        if (orderId <= 0) {
            throw new IllegalArgumentException(
                    "Order ID must be positive");
        }

        try {
            return paymentRepository.findPaymentStatus(orderId);

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to retrieve payment status", e);
        }
    }
}
