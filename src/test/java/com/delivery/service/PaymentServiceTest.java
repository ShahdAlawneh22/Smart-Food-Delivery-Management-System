
package com.delivery.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.sql.SQLException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.delivery.domain.PaymentStatus;
import com.delivery.persistence.PaymentRepository;

/**
 * Tests cash payment service operations using Mockito.
 */
class PaymentServiceTest {

    private PaymentRepository paymentRepository;
    private PaymentService paymentService;

    @BeforeEach
    void setUp() {
        paymentRepository = mock(PaymentRepository.class);
        paymentService = new PaymentService(paymentRepository);
    }

    @Test
    void validCashPaymentIsRegistered() throws SQLException {
        BigDecimal amount = new BigDecimal("21.30");

        when(paymentRepository.registerCashPayment(884, amount))
                .thenReturn(true);

        assertTrue(paymentService.registerCashPayment(884, amount));

        verify(paymentRepository).registerCashPayment(884, amount);
    }

    @Test
    void invalidCashPaymentIsRejected() throws SQLException {
        BigDecimal wrongAmount = new BigDecimal("10.00");

        when(paymentRepository.registerCashPayment(884, wrongAmount))
                .thenReturn(false);

        assertFalse(paymentService.registerCashPayment(
                884, wrongAmount));
    }

    @Test
    void negativePaymentAmountIsRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.registerCashPayment(
                        884, new BigDecimal("-5.00")));

        verifyNoInteractions(paymentRepository);
    }

    @Test
    void zeroPaymentAmountIsRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.registerCashPayment(
                        884, BigDecimal.ZERO));

        verifyNoInteractions(paymentRepository);
    }

    @Test
    void invalidOrderIdIsRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.registerCashPayment(
                        0, new BigDecimal("21.30")));

        verifyNoInteractions(paymentRepository);
    }

    @Test
    void validCashPaymentIsConfirmed() throws SQLException {
        when(paymentRepository.confirmCashPayment(884))
                .thenReturn(true);

        assertTrue(paymentService.confirmCashPayment(884));

        verify(paymentRepository).confirmCashPayment(884);
    }

    @Test
    void repeatedPaymentConfirmationIsRejected()
            throws SQLException {

        when(paymentRepository.confirmCashPayment(884))
                .thenReturn(false);

        assertFalse(paymentService.confirmCashPayment(884));
    }

    @Test
    void pendingPaymentStatusIsReturned() throws SQLException {
        when(paymentRepository.findPaymentStatus(884))
                .thenReturn(PaymentStatus.PENDING);

        assertEquals(
                PaymentStatus.PENDING,
                paymentService.getPaymentStatus(884));
    }

    @Test
    void paidPaymentStatusIsReturned() throws SQLException {
        when(paymentRepository.findPaymentStatus(884))
                .thenReturn(PaymentStatus.PAID);

        assertEquals(
                PaymentStatus.PAID,
                paymentService.getPaymentStatus(884));
    }

    @Test
    void databaseFailureIsHandled() throws SQLException {
        when(paymentRepository.confirmCashPayment(884))
                .thenThrow(new SQLException("Database error"));

        assertThrows(
                IllegalStateException.class,
                () -> paymentService.confirmCashPayment(884));
    }
}
