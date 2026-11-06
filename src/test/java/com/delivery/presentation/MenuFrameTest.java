
package com.delivery.presentation;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.awt.GraphicsEnvironment;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JSpinner;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.delivery.service.ExpressPricingStrategy;
import com.delivery.service.NormalPricingStrategy;
import com.delivery.service.OrderService;
import com.delivery.service.PeakHourPricingStrategy;
import com.delivery.service.PromotionalPricingStrategy;

class MenuFrameTest {

    private MenuFrame frame;

    @BeforeEach
    void setUp() throws Exception {

        Assumptions.assumeFalse(
                GraphicsEnvironment.isHeadless(),
                "Swing GUI requires a graphical environment"
        );

        SwingUtilities.invokeAndWait(() -> {
            frame = new MenuFrame(
                    1,
                    null,
                    mock(OrderService.class)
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

    private Object getPrivateField(String name)
            throws ReflectiveOperationException {

        Field field = MenuFrame.class.getDeclaredField(name);
        field.setAccessible(true);

        return field.get(frame);
    }

    private Object invokePrivateMethod(
            String methodName,
            Class<?>[] parameterTypes,
            Object... arguments)
            throws ReflectiveOperationException {

        Method method = MenuFrame.class.getDeclaredMethod(
                methodName,
                parameterTypes
        );

        method.setAccessible(true);

        return method.invoke(frame, arguments);
    }

    @Test
    void testMenuFrameInitialState() throws Exception {

        SwingUtilities.invokeAndWait(() -> {

            try {
                assertEquals(
                        "Restaurant Menu - Place Order",
                        frame.getTitle()
                );

                @SuppressWarnings("unchecked")
                DefaultListModel<String> menuModel =
                        (DefaultListModel<String>)
                        getPrivateField("menuListModel");

                @SuppressWarnings("unchecked")
                DefaultListModel<String> cartModel =
                        (DefaultListModel<String>)
                        getPrivateField("cartListModel");

                JLabel totalLabel =
                        (JLabel) getPrivateField("totalLabel");

                assertTrue(
                        menuModel.size() > 0,
                        "Restaurant 1 should have available items"
                );

                assertEquals(0, cartModel.size());

                assertEquals(
                        "Total: 0.00",
                        totalLabel.getText()
                );

            } catch (ReflectiveOperationException e) {
                throw new AssertionError(e);
            }
        });
    }

    @Test
    void testAddAndRemoveItemsFromCart() throws Exception {

        SwingUtilities.invokeAndWait(() -> {

            try {
                @SuppressWarnings("unchecked")
                JList<String> menuList =
                        (JList<String>)
                        getPrivateField("menuList");

                @SuppressWarnings("unchecked")
                JList<String> cartList =
                        (JList<String>)
                        getPrivateField("cartList");

                @SuppressWarnings("unchecked")
                DefaultListModel<String> cartModel =
                        (DefaultListModel<String>)
                        getPrivateField("cartListModel");

                JSpinner quantitySpinner =
                        (JSpinner)
                        getPrivateField("quantitySpinner");

                JLabel totalLabel =
                        (JLabel)
                        getPrivateField("totalLabel");

                assertTrue(menuList.getModel().getSize() > 0);

                menuList.setSelectedIndex(0);
                quantitySpinner.setValue(2);

                invokePrivateMethod(
                        "addToCart",
                        new Class<?>[0]
                );

                assertEquals(1, cartModel.size());

                assertNotEquals(
                        "Total: 0.00",
                        totalLabel.getText()
                );

                assertTrue(
                        cartModel.getElementAt(0).contains("x 2")
                );

                cartList.setSelectedIndex(0);

                invokePrivateMethod(
                        "removeFromCart",
                        new Class<?>[0]
                );

                assertEquals(0, cartModel.size());

                assertEquals(
                        "Total: 0.00",
                        totalLabel.getText()
                );

            } catch (ReflectiveOperationException e) {
                throw new AssertionError(e);
            }
        });
    }

    @Test
    void testAllPricingStrategies() throws Exception {

        SwingUtilities.invokeAndWait(() -> {

            try {
                Class<?>[] parameters = { int.class };

                Object normal = invokePrivateMethod(
                        "selectPricingStrategy",
                        parameters,
                        0
                );

                Object peak = invokePrivateMethod(
                        "selectPricingStrategy",
                        parameters,
                        1
                );

                Object express = invokePrivateMethod(
                        "selectPricingStrategy",
                        parameters,
                        2
                );

                Object promotional = invokePrivateMethod(
                        "selectPricingStrategy",
                        parameters,
                        3
                );

                assertInstanceOf(
                        NormalPricingStrategy.class,
                        normal
                );

                assertInstanceOf(
                        PeakHourPricingStrategy.class,
                        peak
                );

                assertInstanceOf(
                        ExpressPricingStrategy.class,
                        express
                );

                assertInstanceOf(
                        PromotionalPricingStrategy.class,
                        promotional
                );

            } catch (ReflectiveOperationException e) {
                throw new AssertionError(e);
            }
        });
    }

    @Test
    void testInvalidPricingStrategyIsRejected() throws Exception {

        SwingUtilities.invokeAndWait(() -> {

            try {
                InvocationTargetException exception =
                        assertThrows(
                                InvocationTargetException.class,
                                () -> invokePrivateMethod(
                                        "selectPricingStrategy",
                                        new Class<?>[] { int.class },
                                        99
                                )
                        );

                assertInstanceOf(
                        IllegalArgumentException.class,
                        exception.getCause()
                );

            } catch (AssertionError e) {
                throw e;
            }
        });
    }
}
