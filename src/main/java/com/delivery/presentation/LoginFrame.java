
package com.delivery.presentation;

import javax.swing.*;
import java.awt.*;

import com.delivery.domain.User;
import com.delivery.service.LoginService;

public class LoginFrame extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;

    private LoginService loginService = new LoginService();

    public LoginFrame() {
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

            // Pass the logged-in user to RestaurantFrame
            RestaurantFrame restaurantFrame =
                    new RestaurantFrame(user);

            // Open the restaurants window
            restaurantFrame.setVisible(true);

            // Close the login window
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
