
package com.delivery.presentation;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import com.delivery.domain.Order;
import com.delivery.domain.Role;
import com.delivery.domain.User;
import com.delivery.service.OrderService;
import com.delivery.service.PricingStrategy;

class MenuFrameFlowTest {

    private User customer() {
        User user = mock(User.class);

        when(user.getRole()).thenReturn(Role.CUSTOMER);
        when(user.getId()).thenReturn(1);

        return user;
    }

    private Object field(MenuFrame frame, String name) {
        try {
            Field f = MenuFrame.class.getDeclaredField(name);
            f.setAccessible(true);
            return f.get(frame);
        } catch (Exception e) {
            throw new AssertionError(e);
        }
    }

    private void invoke(MenuFrame frame, String name) {
        try {
            Method method = MenuFrame.class.getDeclaredMethod(name);
            method.setAccessible(true);
            method.invoke(frame);
        } catch (java.lang.reflect.InvocationTargetException e) {
            throw new AssertionError(e.getCause());
        } catch (Exception e) {
            throw new AssertionError(e);
        }
    }

    private void collectTextFields(
            Container container,
            List<JTextField> result) {

        for (Component component : container.getComponents()) {

            if (component instanceof JTextField textField) {
                result.add(textField);
            }

            if (component instanceof Container nested) {
                collectTextFields(nested, result);
            }
        }
    }

    @Test
    void testPlaceOrderWithValidInformation() throws Exception {

        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless());

        SwingUtilities.invokeAndWait(() -> {

            OrderService orderService = mock(OrderService.class);
            MenuFrame frame = null;

            try (MockedStatic<JOptionPane> dialogs =
                    mockStatic(JOptionPane.class)) {

                when(orderService.createOrder(
                        any(Order.class),
                        anyString(),
                        anyString(),
                        any(BigDecimal.class),
                        any(PricingStrategy.class)
                )).thenReturn(500);

                dialogs.when(() ->
                        JOptionPane.showConfirmDialog(
                                any(),
                                any(),
                                anyString(),
                                anyInt(),
                                anyInt()
                        )
                ).thenAnswer(invocation -> {

                    Object message = invocation.getArgument(1);

                    if (message instanceof JPanel panel) {

                        List<JTextField> fields = new ArrayList<>();
                        collectTextFields(panel, fields);

                        assertTrue(fields.size() >= 4);

                        fields.get(0).setText("Nablus");
                        fields.get(1).setText(
                                "Rafidia Street, Building 12");
                        fields.get(2).setText("3");
                    }

                    return JOptionPane.YES_OPTION;
                });

                frame = new MenuFrame(
                        1,
                        customer(),
                        orderService
                );

                @SuppressWarnings("unchecked")
                JList<String> menuList =
                        (JList<String>) field(frame, "menuList");

                assertTrue(menuList.getModel().getSize() > 0);

                menuList.setSelectedIndex(0);

                invoke(frame, "addToCart");
                invoke(frame, "placeOrder");

                verify(orderService).createOrder(
                        any(Order.class),
                        eq("Nablus"),
                        eq("Rafidia Street, Building 12"),
                        eq(new BigDecimal("3")),
                        any(PricingStrategy.class)
                );

                @SuppressWarnings("unchecked")
                List<Object> cart =
                        (List<Object>) field(frame, "cartItems");

                assertTrue(
                        cart.isEmpty(),
                        "Cart should be empty after successful order"
                );

            } finally {
                if (frame != null) {
                    frame.dispose();
                }
            }
        });
    }

    @Test
    void testCancelOrderSuccessfully() throws Exception {

        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless());

        SwingUtilities.invokeAndWait(() -> {

            OrderService orderService = mock(OrderService.class);
            MenuFrame frame = null;

            try (MockedStatic<JOptionPane> dialogs =
                    mockStatic(JOptionPane.class)) {

                dialogs.when(() ->
                        JOptionPane.showInputDialog(
                                any(),
                                any(),
                                anyString(),
                                anyInt()
                        )
                ).thenReturn("42");

                dialogs.when(() ->
                        JOptionPane.showConfirmDialog(
                                any(),
                                any(),
                                anyString(),
                                anyInt(),
                                anyInt()
                        )
                ).thenReturn(JOptionPane.YES_OPTION);

                when(orderService.cancelOrder(42, 1))
                        .thenReturn(true);

                frame = new MenuFrame(
                        1,
                        customer(),
                        orderService
                );

                invoke(frame, "cancelOrder");

                verify(orderService).cancelOrder(42, 1);

            } finally {
                if (frame != null) {
                    frame.dispose();
                }
            }
        });
    }

    @Test
    void testCancelOrderWithInvalidId() throws Exception {

        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless());

        SwingUtilities.invokeAndWait(() -> {

            OrderService orderService = mock(OrderService.class);
            MenuFrame frame = null;

            try (MockedStatic<JOptionPane> dialogs =
                    mockStatic(JOptionPane.class)) {

                dialogs.when(() ->
                        JOptionPane.showInputDialog(
                                any(),
                                any(),
                                anyString(),
                                anyInt()
                        )
                ).thenReturn("abc");

                frame = new MenuFrame(
                        1,
                        customer(),
                        orderService
                );

                invoke(frame, "cancelOrder");

                verify(orderService, never()).cancelOrder(
                        anyInt(),
                        anyInt()
                );

            } finally {
                if (frame != null) {
                    frame.dispose();
                }
            }
        });
    }
}
