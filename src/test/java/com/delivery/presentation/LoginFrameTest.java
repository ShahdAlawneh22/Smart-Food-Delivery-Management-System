
package com.delivery.presentation;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.lang.reflect.Field;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.delivery.service.DriverAssignmentService;
import com.delivery.service.OrderService;
import com.delivery.service.OrderStatusService;

class LoginFrameTest {

    private LoginFrame frame;

    private OrderService orderService;
    private OrderStatusService orderStatusService;
    private DriverAssignmentService driverAssignmentService;

    @BeforeEach
    void setUp() throws Exception {

        Assumptions.assumeFalse(
                GraphicsEnvironment.isHeadless(),
                "Swing tests require a graphical environment"
        );

        orderService = mock(OrderService.class);

        orderStatusService = mock(
                OrderStatusService.class
        );

        driverAssignmentService = mock(
                DriverAssignmentService.class
        );

        SwingUtilities.invokeAndWait(() -> {

            frame = new LoginFrame(
                    orderService,
                    orderStatusService,
                    driverAssignmentService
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

    private Object getPrivateField(String fieldName) {

        try {

            Field field = LoginFrame.class.getDeclaredField(
                    fieldName
            );

            field.setAccessible(true);

            return field.get(frame);

        } catch (ReflectiveOperationException e) {

            throw new AssertionError(e);
        }
    }

    private JButton findButton(
            Container container,
            String buttonText) {

        for (Component component :
                container.getComponents()) {

            if (component instanceof JButton) {

                JButton button = (JButton) component;

                if (buttonText.equals(button.getText())) {
                    return button;
                }
            }

            if (component instanceof Container) {

                JButton result = findButton(
                        (Container) component,
                        buttonText
                );

                if (result != null) {
                    return result;
                }
            }
        }

        return null;
    }

    @Test
    void testLoginFrameInitialization() throws Exception {

        SwingUtilities.invokeAndWait(() -> {

            assertEquals(
                    "Smart Food Delivery System - Login",
                    frame.getTitle()
            );

            assertEquals(450, frame.getWidth());

            assertEquals(320, frame.getHeight());

            assertFalse(frame.isResizable());

            assertEquals(
                    JFrame.EXIT_ON_CLOSE,
                    frame.getDefaultCloseOperation()
            );

            assertNotNull(frame.getContentPane());
        });
    }

    @Test
    void testUsernameAndPasswordFieldsExist()
            throws Exception {

        SwingUtilities.invokeAndWait(() -> {

            JTextField usernameField =
                    (JTextField) getPrivateField(
                            "txtUsername"
                    );

            JPasswordField passwordField =
                    (JPasswordField) getPrivateField(
                            "txtPassword"
                    );

            assertNotNull(usernameField);
            assertNotNull(passwordField);

            assertEquals("", usernameField.getText());

            assertEquals(
                    0,
                    passwordField.getPassword().length
            );
        });
    }

    @Test
    void testUsernameAndPasswordCanBeEntered()
            throws Exception {

        SwingUtilities.invokeAndWait(() -> {

            JTextField usernameField =
                    (JTextField) getPrivateField(
                            "txtUsername"
                    );

            JPasswordField passwordField =
                    (JPasswordField) getPrivateField(
                            "txtPassword"
                    );

            usernameField.setText("customer");

            passwordField.setText("test123");

            assertEquals(
                    "customer",
                    usernameField.getText()
            );

            assertArrayEquals(
                    "test123".toCharArray(),
                    passwordField.getPassword()
            );

            usernameField.setText("");

            passwordField.setText("");

            assertEquals(
                    "",
                    usernameField.getText()
            );

            assertEquals(
                    0,
                    passwordField.getPassword().length
            );
        });
    }

    @Test
    void testLoginAndExitButtonsExist()
            throws Exception {

        SwingUtilities.invokeAndWait(() -> {

            JButton loginButton = findButton(
                    frame.getContentPane(),
                    "Login"
            );

            JButton exitButton = findButton(
                    frame.getContentPane(),
                    "Exit"
            );

            assertNotNull(loginButton);

            assertNotNull(exitButton);

            assertTrue(loginButton.isEnabled());

            assertTrue(exitButton.isEnabled());

            assertTrue(
                    loginButton.getActionListeners().length > 0
            );

            assertTrue(
                    exitButton.getActionListeners().length > 0
            );
        });
    }

    @Test
    void testSharedServicesAreStored()
            throws Exception {

        SwingUtilities.invokeAndWait(() -> {

            assertSame(
                    orderService,
                    getPrivateField("orderService")
            );

            assertSame(
                    orderStatusService,
                    getPrivateField("orderStatusService")
            );

            assertSame(
                    driverAssignmentService,
                    getPrivateField("driverAssignmentService")
            );

            assertNotNull(
                    getPrivateField("loginService")
            );
        });
    }

    @Test
    void testNullServicesAreRejected()
            throws Exception {

        SwingUtilities.invokeAndWait(() -> {

            assertThrows(
                    NullPointerException.class,
                    () -> new LoginFrame(
                            null,
                            orderStatusService,
                            driverAssignmentService
                    )
            );

            assertThrows(
                    NullPointerException.class,
                    () -> new LoginFrame(
                            orderService,
                            null,
                            driverAssignmentService
                    )
            );

            assertThrows(
                    NullPointerException.class,
                    () -> new LoginFrame(
                            orderService,
                            orderStatusService,
                            null
                    )
            );
        });
    }
}
