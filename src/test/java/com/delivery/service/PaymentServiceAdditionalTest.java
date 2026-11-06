
package com.delivery.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.sql.SQLException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.delivery.persistence.PaymentRepository;

class PaymentServiceAdditionalTest {

    private PaymentRepository repository;
    private PaymentService service;

    @BeforeEach
    void setUp() {
        repository = mock(PaymentRepository.class);
        service = new PaymentService(repository);
    }

    @Test
    void testDefaultConstructor() {

        assertDoesNotThrow(
                () -> new PaymentService()
        );
    }

    @Test
    void testNullRepositoryIsRejected() {

        assertThrows(
                NullPointerException.class,
                () -> new PaymentService(null)
        );
    }

    @Test
    void testNullPaymentAmountIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.registerCashPayment(
                        10,
                        null
                )
        );

        verifyNoInteractions(repository);
    }

    @Test
    void testNegativeOrderIdForRegistrationIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.registerCashPayment(
                        -10,
                        new BigDecimal("20.00")
                )
        );

        verifyNoInteractions(repository);
    }

    @Test
    void testInvalidOrderIdForConfirmationIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.confirmCashPayment(0)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.confirmCashPayment(-5)
        );

        verifyNoInteractions(repository);
    }

    @Test
    void testInvalidOrderIdForStatusIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.getPaymentStatus(0)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.getPaymentStatus(-5)
        );

        verifyNoInteractions(repository);
    }

    @Test
    void testPaymentStatusReturnsNullWhenNotFound()
            throws SQLException {

        when(repository.findPaymentStatus(50))
                .thenReturn(null);

        assertNull(
                service.getPaymentStatus(50)
        );

        verify(repository).findPaymentStatus(50);
    }

    @Test
    void testDatabaseFailureDuringRegistration()
            throws SQLException {

        BigDecimal amount =
                new BigDecimal("25.50");

        when(repository.registerCashPayment(
                10,
                amount
        )).thenThrow(
                new SQLException("Database unavailable")
        );

        IllegalStateException exception =
                assertThrows(
                        IllegalStateException.class,
                        () -> service.registerCashPayment(
                                10,
                                amount
                        )
                );

        assertInstanceOf(
                SQLException.class,
                exception.getCause()
        );

        assertEquals(
                "Unable to register cash payment",
                exception.getMessage()
        );
    }

    @Test
    void testDatabaseFailureDuringPaymentStatus()
            throws SQLException {

        when(repository.findPaymentStatus(10))
                .thenThrow(
                        new SQLException("Database unavailable")
                );

        IllegalStateException exception =
                assertThrows(
                        IllegalStateException.class,
                        () -> service.getPaymentStatus(10)
                );

        assertInstanceOf(
                SQLException.class,
                exception.getCause()
        );

        assertEquals(
                "Unable to retrieve payment status",
                exception.getMessage()
        );
    }
}
