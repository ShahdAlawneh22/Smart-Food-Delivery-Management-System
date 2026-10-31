
package com.delivery.presentation;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.Objects;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import com.delivery.domain.OrderStatus;
import com.delivery.domain.Role;
import com.delivery.domain.User;
import com.delivery.service.DriverAssignmentService;
import com.delivery.service.DriverSelectionStrategy;
import com.delivery.service.FastestDriverStrategy;
import com.delivery.service.NearestDriverStrategy;
import com.delivery.service.OrderStatusService;

/**
 * Provides the order management frame component of the Smart Food Delivery Management System.
 */
public class OrderManagementFrame extends JFrame {

    /** Holds the current User used by this frame. */
    private final User currentUser;
    /** Holds the order Status Service used by this frame. */
    private final OrderStatusService orderStatusService;
    /** Holds the driver Assignment Service used by this frame. */
    private final DriverAssignmentService driverAssignmentService;

    /** Holds the order Id Field used by this frame. */
    private final JTextField orderIdField;
    /** Holds the strategy Box used by this frame. */
    private final JComboBox<String> strategyBox;
    /** Holds the status Box used by this frame. */
    private final JComboBox<OrderStatus> statusBox;

    /**
     * Creates a order management frame instance.
     *
     * @param currentUser the current user value
     * @param orderStatusService the order status service value
     * @param driverAssignmentService the driver assignment service value
     */
    public OrderManagementFrame(
            User currentUser,
            OrderStatusService orderStatusService,
            DriverAssignmentService driverAssignmentService) {

        this.currentUser = Objects.requireNonNull(
                currentUser, "User cannot be null");

        this.orderStatusService = Objects.requireNonNull(
                orderStatusService, "OrderStatusService cannot be null");

        this.driverAssignmentService = Objects.requireNonNull(
                driverAssignmentService,
                "DriverAssignmentService cannot be null");

        if (currentUser.getRole() != Role.MANAGER) {
            throw new IllegalArgumentException(
                    "Only managers can access order management");
        }

        setTitle("Smart Food Delivery - Order Management");
        setSize(520, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        orderIdField = new JTextField(15);

        strategyBox = new JComboBox<>(
                new String[] {
                    "Nearest Driver",
                    "Fastest Driver"
                });

        statusBox = new JComboBox<>(OrderStatus.values());

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 15));
        formPanel.add(new JLabel("Order ID:"));
        formPanel.add(orderIdField);
        formPanel.add(new JLabel("Driver Selection Strategy:"));
        formPanel.add(strategyBox);
        formPanel.add(new JLabel("New Order Status:"));
        formPanel.add(statusBox);

        JButton assignButton = new JButton("Assign Driver");
        JButton updateButton = new JButton("Update Status");

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(assignButton);
        buttonPanel.add(updateButton);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 15));
        mainPanel.setBorder(
                javax.swing.BorderFactory.createEmptyBorder(
                        25, 25, 25, 25));

        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        assignButton.addActionListener(e -> assignDriver());
        updateButton.addActionListener(e -> updateStatus());
    }

    private int readOrderId() {
        int orderId;

        try {
            orderId = Integer.parseInt(orderIdField.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Please enter a valid Order ID.");
        }

        if (orderId <= 0) {
            throw new IllegalArgumentException(
                    "Order ID must be positive.");
        }

        return orderId;
    }

    private void assignDriver() {
        try {
            int orderId = readOrderId();

            DriverSelectionStrategy strategy =
                    strategyBox.getSelectedIndex() == 0
                            ? new NearestDriverStrategy()
                            : new FastestDriverStrategy();

            int driverId = driverAssignmentService.assignDriver(
                    orderId, strategy);

            JOptionPane.showMessageDialog(
                    this,
                    "Driver assigned successfully!\n"
                    + "Order ID: " + orderId
                    + "\nDriver ID: " + driverId,
                    "Assignment Successful",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(
                    this, e.getMessage(),
                    "Assignment Failed",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateStatus() {
        try {
            int orderId = readOrderId();

            // Read the owner of the order from the database.
            // This ID identifies the notification recipient.
            // It is not the manager's user ID.
            int customerId = findOrderCustomerId(orderId);

            if (customerId <= 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Order not found.",
                        "Update Rejected",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            OrderStatus selectedStatus =
                    (OrderStatus) statusBox.getSelectedItem();

            boolean updated = orderStatusService.updateOrderStatus(
                    orderId, customerId, selectedStatus);

            JOptionPane.showMessageDialog(
                    this,
                    updated
                            ? "Order status updated to " + selectedStatus
                            : "Invalid status transition or order unavailable.",
                    updated ? "Update Successful" : "Update Rejected",
                    updated ? JOptionPane.INFORMATION_MESSAGE
                            : JOptionPane.WARNING_MESSAGE);

        } catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(
                    this, e.getMessage(),
                    "Status Update Failed",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private int findOrderCustomerId(int orderId) {
        try {
            return new com.delivery.persistence.OrderRepository()
                    .findCustomerIdByOrderId(orderId);
        } catch (java.sql.SQLException e) {
            throw new IllegalStateException(
                    "Unable to find the order customer", e);
        }
    }
}
