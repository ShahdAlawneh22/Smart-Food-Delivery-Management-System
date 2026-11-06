
package com.delivery.presentation;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.awt.GraphicsEnvironment;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;

import javax.swing.JComboBox;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.delivery.domain.OrderStatus;
import com.delivery.domain.Role;
import com.delivery.domain.User;
import com.delivery.persistence.OrderRepository;
import com.delivery.service.DriverAssignmentService;
import com.delivery.service.OrderStatusService;
import com.delivery.service.PaymentService;

class OrderManagementFrameTest {

    private OrderManagementFrame frame;

    private User manager;
    private OrderStatusService orderStatusService;
    private DriverAssignmentService driverAssignmentService;
    private PaymentService paymentService;
    private OrderRepository orderRepository;

    @BeforeEach
    void setUp() throws Exception {

        Assumptions.assumeFalse(
                GraphicsEnvironment.isHeadless(),
                "Swing tests require a graphical environment"
        );

        manager = mock(User.class);
        when(manager.getRole()).thenReturn(Role.MANAGER);

        orderStatusService = mock(OrderStatusService.class);
        driverAssignmentService =
                mock(DriverAssignmentService.class);
        paymentService = mock(PaymentService.class);
        orderRepository = mock(OrderRepository.class);

        SwingUtilities.invokeAndWait(() -> {

            frame = new OrderManagementFrame(
                    manager,
                    orderStatusService,
                    driverAssignmentService,
                    paymentService,
                    orderRepository
            );
        });
    }

    @AfterEach
    void tearDown() throws Exception {

        if (frame != null) {
            SwingUtilities.invokeAndWait(
                    () -> frame.dispose()
            );
        }
    }

    private Object getField(String fieldName) {

        try {
            Field field =
                    OrderManagementFrame.class.getDeclaredField(
                            fieldName
                    );

            field.setAccessible(true);

            return field.get(frame);

        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }

    private Object invokeMethod(String methodName) {

        try {
            Method method =
                    OrderManagementFrame.class.getDeclaredMethod(
                            methodName
                    );

            method.setAccessible(true);

            return method.invoke(frame);

        } catch (InvocationTargetException e) {

            Throwable cause = e.getCause();

            if (cause instanceof RuntimeException) {
                throw (RuntimeException) cause;
            }

            throw new AssertionError(cause);

        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }

    @Test
    void testManagerFrameInitialization() throws Exception {

        SwingUtilities.invokeAndWait(() -> {

            assertEquals(
                    "Smart Food Delivery - Order Management",
                    frame.getTitle()
            );

            assertEquals(650, frame.getWidth());
            assertEquals(430, frame.getHeight());

            assertFalse(frame.isResizable());

            JTextField orderId =
                    (JTextField) getField("orderIdField");

            JTextField paymentAmount =
                    (JTextField) getField("paymentAmountField");

            assertNotNull(orderId);
            assertNotNull(paymentAmount);

            assertEquals("", orderId.getText());
            assertEquals("", paymentAmount.getText());
        });
    }

    @Test
    void testDriverSelectionOptions() throws Exception {

        SwingUtilities.invokeAndWait(() -> {

            @SuppressWarnings("unchecked")
            JComboBox<String> strategyBox =
                    (JComboBox<String>)
                    getField("strategyBox");

            assertEquals(2, strategyBox.getItemCount());

            assertEquals(
                    "Nearest Driver",
                    strategyBox.getItemAt(0)
            );

            assertEquals(
                    "Fastest Driver",
                    strategyBox.getItemAt(1)
            );

            assertEquals(0, strategyBox.getSelectedIndex());

            strategyBox.setSelectedIndex(1);

            assertEquals(
                    "Fastest Driver",
                    strategyBox.getSelectedItem()
            );
        });
    }

    @Test
    void testOrderStatusOptions() throws Exception {

        SwingUtilities.invokeAndWait(() -> {

            @SuppressWarnings("unchecked")
            JComboBox<OrderStatus> statusBox =
                    (JComboBox<OrderStatus>)
                    getField("statusBox");

            assertEquals(
                    OrderStatus.values().length,
                    statusBox.getItemCount()
            );

            for (OrderStatus status : OrderStatus.values()) {
                boolean found = false;

                for (int i = 0; i < statusBox.getItemCount(); i++) {
                    if (status == statusBox.getItemAt(i)) {
                        found = true;
                        break;
                    }
                }

                assertTrue(
                        found,
                        "Missing order status: " + status
                );
            }
        });
    }

    @Test
    void testReadValidOrderId() throws Exception {

        SwingUtilities.invokeAndWait(() -> {

            JTextField orderIdField =
                    (JTextField) getField("orderIdField");

            orderIdField.setText("15");

            assertEquals(
                    15,
                    (Integer) invokeMethod("readOrderId")
            );

            orderIdField.setText(" 25 ");

            assertEquals(
                    25,
                    (Integer) invokeMethod("readOrderId")
            );
        });
    }

    @Test
    void testReadInvalidOrderId() throws Exception {

        SwingUtilities.invokeAndWait(() -> {

            JTextField orderIdField =
                    (JTextField) getField("orderIdField");

            String[] invalidValues = {
                    "",
                    "abc",
                    "1.5",
                    "0",
                    "-5"
            };

            for (String invalid : invalidValues) {

                orderIdField.setText(invalid);

                assertThrows(
                        IllegalArgumentException.class,
                        () -> invokeMethod("readOrderId"),
                        "Should reject Order ID: " + invalid
                );
            }
        });
    }

    @Test
    void testReadValidPaymentAmount() throws Exception {

        SwingUtilities.invokeAndWait(() -> {

            JTextField amountField =
                    (JTextField)
                    getField("paymentAmountField");

            amountField.setText("15.50");

            assertEquals(
                    new BigDecimal("15.50"),
                    invokeMethod("readPaymentAmount")
            );

            amountField.setText("100");

            assertEquals(
                    new BigDecimal("100"),
                    invokeMethod("readPaymentAmount")
            );

            amountField.setText(" 2.75 ");

            assertEquals(
                    new BigDecimal("2.75"),
                    invokeMethod("readPaymentAmount")
            );
        });
    }

    @Test
    void testReadInvalidPaymentAmount() throws Exception {

        SwingUtilities.invokeAndWait(() -> {

            JTextField amountField =
                    (JTextField)
                    getField("paymentAmountField");

            String[] invalidValues = {
                    "",
                    "abc",
                    "0",
                    "-10",
                    "12.345",
                    "1.999"
            };

            for (String invalid : invalidValues) {

                amountField.setText(invalid);

                assertThrows(
                        IllegalArgumentException.class,
                        () -> invokeMethod("readPaymentAmount"),
                        "Should reject amount: " + invalid
                );
            }
        });
    }

    @Test
    void testCustomerCannotAccessManagerFrame() throws Exception {

        SwingUtilities.invokeAndWait(() -> {

            User customer = mock(User.class);

            when(customer.getRole()).thenReturn(
                    Role.CUSTOMER
            );

            IllegalArgumentException exception =
                    assertThrows(
                            IllegalArgumentException.class,
                            () -> new OrderManagementFrame(
                                    customer,
                                    orderStatusService,
                                    driverAssignmentService,
                                    paymentService,
                                    orderRepository
                            )
                    );

            assertTrue(
                    exception.getMessage().contains(
                            "Only managers"
                    )
            );
        });
    }

    @Test
    void testNullDependenciesAreRejected() throws Exception {

        SwingUtilities.invokeAndWait(() -> {

            assertThrows(
                    NullPointerException.class,
                    () -> new OrderManagementFrame(
                            null,
                            orderStatusService,
                            driverAssignmentService,
                            paymentService,
                            orderRepository
                    )
            );

            assertThrows(
                    NullPointerException.class,
                    () -> new OrderManagementFrame(
                            manager,
                            null,
                            driverAssignmentService,
                            paymentService,
                            orderRepository
                    )
            );

            assertThrows(
                    NullPointerException.class,
                    () -> new OrderManagementFrame(
                            manager,
                            orderStatusService,
                            null,
                            paymentService,
                            orderRepository
                    )
            );

            assertThrows(
                    NullPointerException.class,
                    () -> new OrderManagementFrame(
                            manager,
                            orderStatusService,
                            driverAssignmentService,
                            null,
                            orderRepository
                    )
            );

            assertThrows(
                    NullPointerException.class,
                    () -> new OrderManagementFrame(
                            manager,
                            orderStatusService,
                            driverAssignmentService,
                            paymentService,
                            null
                    )
            );
        });
    }
}
