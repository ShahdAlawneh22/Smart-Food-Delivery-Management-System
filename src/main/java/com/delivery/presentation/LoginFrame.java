
package com.delivery.presentation;

import javax.swing.*;
import java.awt.*;
import java.util.Objects;

import com.delivery.domain.Role;
import com.delivery.domain.User;
import com.delivery.service.LoginService;
import com.delivery.service.OrderStatusService;
import com.delivery.service.DriverAssignmentService;
import com.delivery.service.OrderService;

/**
 * Provides the login frame component of the Smart Food Delivery Management System.
 */
public class LoginFrame extends JFrame {

    /** Holds the txt Username used by this frame. */
    private JTextField txtUsername;
    /** Holds the txt Password used by this frame. */
    private JPasswordField txtPassword;

    /** Holds the login Service used by this frame. */
    private LoginService loginService = new LoginService();
    /** Holds the order Service used by this frame. */
    private final OrderService orderService;
    /** Holds the order Status Service used by this frame. */
    private final OrderStatusService orderStatusService;
    /** Holds the driver Assignment Service used by this frame. */
    private final DriverAssignmentService driverAssignmentService;

    // Default constructor for compatibility
 
    /**
     * Creates a login frame instance.
     */
    public LoginFrame() {
        this(
                new OrderService(),
                new OrderStatusService(),
                new DriverAssignmentService()
        );
    }

    // Constructor for compatibility with existing Main calls
    /**
     * Creates a login frame instance.
     *
     * @param orderStatusService the order status service value
     * @param driverAssignmentService the driver assignment service value
     */
    public LoginFrame(
            OrderStatusService orderStatusService,
            DriverAssignmentService driverAssignmentService) {

        this(
                new OrderService(),
                orderStatusService,
                driverAssignmentService
        );
    }

    // Constructor with shared services
    /**
     * Creates a login frame instance.
     *
     * @param orderService the order service value
     * @param orderStatusService the order status service value
     * @param driverAssignmentService the driver assignment service value
     */
    public LoginFrame(
            OrderService orderService,
            OrderStatusService orderStatusService,
            DriverAssignmentService driverAssignmentService) {

        this.orderService = Objects.requireNonNull(
                orderService,
                "OrderService cannot be null"
        );

        this.orderStatusService = Objects.requireNonNull(
                orderStatusService,
                "OrderStatusService cannot be null"
        );

        this.driverAssignmentService = Objects.requireNonNull(
                driverAssignmentService,
                "DriverAssignmentService cannot be null"
        );

        // Keep the original GUI initialization below

        setTitle("Smart Food Delivery System - Login");
        setSize(450, 320);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new GridLayout(5, 1, 10, 10));
        panel.setBorder(
                BorderFactory.createEmptyBorder(20, 30, 20, 30)
        );
        panel.setBackground(new Color(245, 248, 252));

        JLabel lblTitle = new JLabel(
                "Smart Food Delivery System",
                SwingConstants.CENTER
        );
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));

        txtUsername = new JTextField();
        txtPassword = new JPasswordField();

        JPanel usernamePanel = new JPanel(
                new BorderLayout(10, 5)
        );
        usernamePanel.setOpaque(false);
        usernamePanel.add(
                new JLabel("Username:"),
                BorderLayout.NORTH
        );
        usernamePanel.add(
                txtUsername,
                BorderLayout.CENTER
        );

        JPanel passwordPanel = new JPanel(
                new BorderLayout(10, 5)
        );
        passwordPanel.setOpaque(false);
        passwordPanel.add(
                new JLabel("Password:"),
                BorderLayout.NORTH
        );
        passwordPanel.add(
                txtPassword,
                BorderLayout.CENTER
        );

        JButton btnLogin = new JButton("Login");
        JButton btnExit = new JButton("Exit");

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setOpaque(false);
        buttonPanel.add(btnLogin);
        buttonPanel.add(btnExit);

        panel.add(lblTitle);
        panel.add(usernamePanel);
        panel.add(passwordPanel);
        panel.add(buttonPanel);

        add(panel);

        btnLogin.addActionListener(e -> login());
        btnExit.addActionListener(e -> System.exit(0));
    }

    private void login() {

        String username = txtUsername.getText().trim();
        String password = new String(
                txtPassword.getPassword()
        );

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter username and password.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        User user = loginService.login(username, password);

        if (user != null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Login successful! Welcome "
                            + user.getUsername(),
                    "Login Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );

            if (user.getRole() == Role.CUSTOMER) {

                // Customer: browse restaurants and place orders
            	RestaurantFrame restaurantFrame =
            	        new RestaurantFrame(user, orderService);

                restaurantFrame.setVisible(true);

            } else if (user.getRole() == Role.MANAGER) {

                // Manager: assign drivers and update order statuses
                OrderManagementFrame managementFrame =
                        new OrderManagementFrame(
                                user,
                                orderStatusService,
                                driverAssignmentService
                        );

                managementFrame.setVisible(true);

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "This user role is not supported yet.",
                        "Access Denied",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            // Close login only after opening the correct window
            dispose();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Wrong username or password.",
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
