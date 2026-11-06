
package com.delivery.presentation;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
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

import com.delivery.domain.Role;
import com.delivery.domain.User;
import com.delivery.service.OrderService;

class MenuFrameValidationTest {

    private User customer() {
        User user = mock(User.class);
        when(user.getRole()).thenReturn(Role.CUSTOMER);
        when(user.getId()).thenReturn(1);
        return user;
    }

    private MenuFrame createFrame(OrderService service) {
        return new MenuFrame(1, customer(), service);
    }

    private Object field(MenuFrame frame, String name) {
        try {
            Field f = MenuFrame.class.getDeclaredField(name);
            f.setAccessible(true);
            return f.get(frame);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }

    private void invoke(MenuFrame frame, String name) {
        try {
            Method m = MenuFrame.class.getDeclaredMethod(name);
            m.setAccessible(true);
            m.invoke(frame);
        } catch (java.lang.reflect.InvocationTargetException e) {
            throw new AssertionError(e.getCause());
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }

    private void collectFields(
            Container container,
            List<JTextField> fields) {

        for (Component c : container.getComponents()) {
            if (c instanceof JTextField textField) {
                fields.add(textField);
            }
            if (c instanceof Container child) {
                collectFields(child, fields);
            }
        }
    }

    private void addFirstItem(MenuFrame frame) {
        @SuppressWarnings("unchecked")
        JList<String> menu =
                (JList<String>) field(frame, "menuList");

        assertTrue(menu.getModel().getSize() > 0);
        menu.setSelectedIndex(0);
        invoke(frame, "addToCart");
    }

    private void requireGraphics() {
        Assumptions.assumeFalse(
                GraphicsEnvironment.isHeadless(),
                "Swing GUI requires a graphical environment"
        );
    }

    // ==========================================
    // Cancellation Validation
    // ==========================================

    @Test
    void testCancelOrderWhenInputDialogIsClosed()
            throws Exception {

        requireGraphics();

        SwingUtilities.invokeAndWait(() -> {
            OrderService service = mock(OrderService.class);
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
                ).thenReturn(null);

                frame = createFrame(service);
                invoke(frame, "cancelOrder");

                verifyNoInteractions(service);

            } finally {
                if (frame != null) {
                    frame.dispose();
                }
            }
        });
    }

    @Test
    void testCancelOrderWhenIdIsEmpty()
            throws Exception {

        requireGraphics();

        SwingUtilities.invokeAndWait(() -> {
            OrderService service = mock(OrderService.class);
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
                ).thenReturn("   ");

                frame = createFrame(service);
                invoke(frame, "cancelOrder");

                verify(service, never()).cancelOrder(
                        anyInt(), anyInt());

            } finally {
                if (frame != null) {
                    frame.dispose();
                }
            }
        });
    }

    @Test
    void testCancelOrderRejectsNegativeId()
            throws Exception {

        requireGraphics();

        SwingUtilities.invokeAndWait(() -> {
            OrderService service = mock(OrderService.class);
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
                ).thenReturn("-10");

                frame = createFrame(service);
                invoke(frame, "cancelOrder");

                verify(service, never()).cancelOrder(
                        anyInt(), anyInt());

            } finally {
                if (frame != null) {
                    frame.dispose();
                }
            }
        });
    }

    @Test
    void testCancelOrderWhenConfirmationIsNo()
            throws Exception {

        requireGraphics();

        SwingUtilities.invokeAndWait(() -> {
            OrderService service = mock(OrderService.class);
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
                ).thenReturn("45");

                dialogs.when(() ->
                        JOptionPane.showConfirmDialog(
                                any(),
                                any(),
                                anyString(),
                                anyInt(),
                                anyInt()
                        )
                ).thenReturn(JOptionPane.NO_OPTION);

                frame = createFrame(service);
                invoke(frame, "cancelOrder");

                verify(service, never()).cancelOrder(
                        anyInt(), anyInt());

            } finally {
                if (frame != null) {
                    frame.dispose();
                }
            }
        });
    }

    @Test
    void testCancelOrderWhenServiceRejects()
            throws Exception {

        requireGraphics();

        SwingUtilities.invokeAndWait(() -> {
            OrderService service = mock(OrderService.class);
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
                ).thenReturn("45");

                dialogs.when(() ->
                        JOptionPane.showConfirmDialog(
                                any(),
                                any(),
                                anyString(),
                                anyInt(),
                                anyInt()
                        )
                ).thenReturn(JOptionPane.YES_OPTION);

                when(service.cancelOrder(45, 1))
                        .thenReturn(false);

                frame = createFrame(service);
                invoke(frame, "cancelOrder");

                verify(service).cancelOrder(45, 1);

            } finally {
                if (frame != null) {
                    frame.dispose();
                }
            }
        });
    }

    // ==========================================
    // Order Placement Validation
    // ==========================================

    @Test
    void testPlaceOrderWhenCartIsEmpty()
            throws Exception {

        requireGraphics();

        SwingUtilities.invokeAndWait(() -> {
            OrderService service = mock(OrderService.class);
            MenuFrame frame = null;

            try (MockedStatic<JOptionPane> dialogs =
                    mockStatic(JOptionPane.class)) {

                frame = createFrame(service);

                invoke(frame, "placeOrder");

                verifyNoInteractions(service);

            } finally {
                if (frame != null) {
                    frame.dispose();
                }
            }
        });
    }

    @Test
    void testPlaceOrderWhenDeliveryDialogCancelled()
            throws Exception {

        requireGraphics();

        SwingUtilities.invokeAndWait(() -> {
            OrderService service = mock(OrderService.class);
            MenuFrame frame = null;

            try (MockedStatic<JOptionPane> dialogs =
                    mockStatic(JOptionPane.class)) {

                dialogs.when(() ->
                        JOptionPane.showConfirmDialog(
                                any(),
                                any(),
                                anyString(),
                                anyInt(),
                                anyInt()
                        )
                ).thenReturn(JOptionPane.CANCEL_OPTION);

                frame = createFrame(service);
                addFirstItem(frame);

                invoke(frame, "placeOrder");

                verifyNoInteractions(service);

            } finally {
                if (frame != null) {
                    frame.dispose();
                }
            }
        });
    }

    @Test
    void testPlaceOrderRejectsMissingDistance()
            throws Exception {

        requireGraphics();

        SwingUtilities.invokeAndWait(() -> {
            OrderService service = mock(OrderService.class);
            MenuFrame frame = null;

            try (MockedStatic<JOptionPane> dialogs =
                    mockStatic(JOptionPane.class)) {

                dialogs.when(() ->
                        JOptionPane.showConfirmDialog(
                                any(),
                                any(),
                                anyString(),
                                anyInt(),
                                anyInt()
                        )
                ).thenReturn(JOptionPane.OK_OPTION);

                frame = createFrame(service);
                addFirstItem(frame);

                invoke(frame, "placeOrder");

                verifyNoInteractions(service);

            } finally {
                if (frame != null) {
                    frame.dispose();
                }
            }
        });
    }

    @Test
    void testPlaceOrderRejectsNegativeDistance()
            throws Exception {

        requireGraphics();

        SwingUtilities.invokeAndWait(() -> {
            OrderService service = mock(OrderService.class);
            MenuFrame frame = null;

            try (MockedStatic<JOptionPane> dialogs =
                    mockStatic(JOptionPane.class)) {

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
                        collectFields(panel, fields);

                        assertTrue(fields.size() >= 3);
                        fields.get(2).setText("-3");
                    }

                    return JOptionPane.OK_OPTION;
                });

                frame = createFrame(service);
                addFirstItem(frame);

                invoke(frame, "placeOrder");

                verifyNoInteractions(service);

            } finally {
                if (frame != null) {
                    frame.dispose();
                }
            }
        });
    }

    @Test
    void testPlaceOrderRejectsNonNumericDistance()
            throws Exception {

        requireGraphics();

        SwingUtilities.invokeAndWait(() -> {
            OrderService service = mock(OrderService.class);
            MenuFrame frame = null;

            try (MockedStatic<JOptionPane> dialogs =
                    mockStatic(JOptionPane.class)) {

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
                        collectFields(panel, fields);

                        assertTrue(fields.size() >= 3);
                        fields.get(2).setText("abc");
                    }

                    return JOptionPane.OK_OPTION;
                });

                frame = createFrame(service);
                addFirstItem(frame);

                invoke(frame, "placeOrder");

                verifyNoInteractions(service);

            } finally {
                if (frame != null) {
                    frame.dispose();
                }
            }
        });
    }
}
