
package com.delivery.presentation;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.awt.GraphicsEnvironment;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.sql.SQLException;

import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import com.delivery.domain.OrderStatus;
import com.delivery.domain.PaymentStatus;
import com.delivery.domain.Role;
import com.delivery.domain.User;
import com.delivery.persistence.OrderRepository;
import com.delivery.service.DriverAssignmentService;
import com.delivery.service.DriverSelectionStrategy;
import com.delivery.service.OrderStatusService;
import com.delivery.service.PaymentService;

class OrderManagementFlowTest {

    private OrderManagementFrame frame;
    private OrderStatusService statusService;
    private DriverAssignmentService driverService;
    private PaymentService paymentService;
    private OrderRepository repository;

    @BeforeEach
    void setUp() throws Exception {
        Assumptions.assumeFalse(
                GraphicsEnvironment.isHeadless()
        );

        statusService = mock(OrderStatusService.class);
        driverService = mock(DriverAssignmentService.class);
        paymentService = mock(PaymentService.class);
        repository = mock(OrderRepository.class);

        User manager = mock(User.class);
        when(manager.getRole()).thenReturn(Role.MANAGER);

        SwingUtilities.invokeAndWait(() ->
                frame = new OrderManagementFrame(
                        manager,
                        statusService,
                        driverService,
                        paymentService,
                        repository
                )
        );
    }

    @AfterEach
    void tearDown() throws Exception {
        if (frame != null) {
            SwingUtilities.invokeAndWait(
                    () -> frame.dispose()
            );
        }
    }

    private Object field(String name) {
        try {
            Field f = OrderManagementFrame.class
                    .getDeclaredField(name);
            f.setAccessible(true);
            return f.get(frame);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }

    private void orderId(String value) {
        ((JTextField) field("orderIdField"))
                .setText(value);
    }

    private void amount(String value) {
        ((JTextField) field("paymentAmountField"))
                .setText(value);
    }

    private void invoke(String name) {
        try {
            Method m = OrderManagementFrame.class
                    .getDeclaredMethod(name);
            m.setAccessible(true);
            m.invoke(frame);
        } catch (java.lang.reflect.InvocationTargetException e) {
            throw new AssertionError(e.getCause());
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }

    private MockedStatic<JOptionPane> dialogs() {
        return mockStatic(JOptionPane.class);
    }

    @Test
    void testAssignNearestDriver() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try (MockedStatic<JOptionPane> ignored = dialogs()) {
                orderId("12");

                @SuppressWarnings("unchecked")
                JComboBox<String> box =
                        (JComboBox<String>) field("strategyBox");

                box.setSelectedIndex(0);

                when(driverService.assignDriver(
                        eq(12),
                        any(DriverSelectionStrategy.class)
                )).thenReturn(7);

                invoke("assignDriver");

                verify(driverService).assignDriver(
                        eq(12),
                        any(DriverSelectionStrategy.class)
                );
            }
        });
    }

    @Test
    void testAssignFastestDriver() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try (MockedStatic<JOptionPane> ignored = dialogs()) {
                orderId("13");

                @SuppressWarnings("unchecked")
                JComboBox<String> box =
                        (JComboBox<String>) field("strategyBox");

                box.setSelectedIndex(1);

                when(driverService.assignDriver(
                        eq(13),
                        any(DriverSelectionStrategy.class)
                )).thenReturn(8);

                invoke("assignDriver");

                verify(driverService).assignDriver(
                        eq(13),
                        any(DriverSelectionStrategy.class)
                );
            }
        });
    }

    @Test
    void testInvalidOrderIdPreventsAssignment()
            throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try (MockedStatic<JOptionPane> ignored = dialogs()) {
                orderId("abc");
                invoke("assignDriver");
                verifyNoInteractions(driverService);
            }
        });
    }

    @Test
    void testUpdateStatusSuccessfully() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try (MockedStatic<JOptionPane> ignored = dialogs()) {
                try {
                    orderId("20");

                    when(repository.findCustomerIdByOrderId(20))
                            .thenReturn(3);

                    @SuppressWarnings("unchecked")
                    JComboBox<OrderStatus> box =
                            (JComboBox<OrderStatus>)
                                    field("statusBox");

                    box.setSelectedItem(OrderStatus.CONFIRMED);

                    when(statusService.updateOrderStatus(
                            20, 3, OrderStatus.CONFIRMED
                    )).thenReturn(true);

                    invoke("updateStatus");

                    verify(statusService).updateOrderStatus(
                            20, 3, OrderStatus.CONFIRMED
                    );
                } catch (SQLException e) {
                    throw new AssertionError(e);
                }
            }
        });
    }

    @Test
    void testUpdateStatusRejectsUnknownOrder()
            throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try (MockedStatic<JOptionPane> ignored = dialogs()) {
                try {
                    orderId("99");

                    when(repository.findCustomerIdByOrderId(99))
                            .thenReturn(0);

                    invoke("updateStatus");

                    verifyNoInteractions(statusService);
                } catch (SQLException e) {
                    throw new AssertionError(e);
                }
            }
        });
    }

    @Test
    void testRegisterCashPaymentSuccessfully()
            throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try (MockedStatic<JOptionPane> ignored = dialogs()) {
                orderId("30");
                amount("25.50");

                when(paymentService.registerCashPayment(
                        30, new BigDecimal("25.50")
                )).thenReturn(true);

                invoke("registerCashPayment");

                verify(paymentService).registerCashPayment(
                        30, new BigDecimal("25.50")
                );
            }
        });
    }

    @Test
    void testRegisterCashPaymentRejected()
            throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try (MockedStatic<JOptionPane> ignored = dialogs()) {
                orderId("31");
                amount("10.00");

                when(paymentService.registerCashPayment(
                        31, new BigDecimal("10.00")
                )).thenReturn(false);

                invoke("registerCashPayment");

                verify(paymentService).registerCashPayment(
                        31, new BigDecimal("10.00")
                );
            }
        });
    }

    @Test
    void testConfirmCashPaymentSuccessfully()
            throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try (MockedStatic<JOptionPane> dialogs = dialogs()) {
                orderId("40");

                dialogs.when(() ->
                        JOptionPane.showConfirmDialog(
                                any(),
                                any(),
                                anyString(),
                                anyInt(),
                                anyInt()
                        )
                ).thenReturn(JOptionPane.YES_OPTION);

                when(paymentService.confirmCashPayment(40))
                        .thenReturn(true);

                invoke("confirmCashPayment");

                verify(paymentService)
                        .confirmCashPayment(40);
            }
        });
    }

    @Test
    void testConfirmCashPaymentCancelled()
            throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try (MockedStatic<JOptionPane> dialogs = dialogs()) {
                orderId("41");

                dialogs.when(() ->
                        JOptionPane.showConfirmDialog(
                                any(),
                                any(),
                                anyString(),
                                anyInt(),
                                anyInt()
                        )
                ).thenReturn(JOptionPane.NO_OPTION);

                invoke("confirmCashPayment");

                verifyNoInteractions(paymentService);
            }
        });
    }

    @Test
    void testCheckPaymentStatusFound()
            throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try (MockedStatic<JOptionPane> ignored = dialogs()) {
                orderId("50");

                when(paymentService.getPaymentStatus(50))
                        .thenReturn(PaymentStatus.PAID);

                invoke("checkPaymentStatus");

                verify(paymentService)
                        .getPaymentStatus(50);
            }
        });
    }

    @Test
    void testCheckPaymentStatusNotFound()
            throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try (MockedStatic<JOptionPane> ignored = dialogs()) {
                orderId("51");

                when(paymentService.getPaymentStatus(51))
                        .thenReturn(null);

                invoke("checkPaymentStatus");

                verify(paymentService)
                        .getPaymentStatus(51);
            }
        });
    }

    @Test
    void testInvalidOrderIdPreventsPaymentCheck()
            throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try (MockedStatic<JOptionPane> ignored = dialogs()) {
                orderId("-1");

                invoke("checkPaymentStatus");

                verifyNoInteractions(paymentService);
            }
        });
    }
}
