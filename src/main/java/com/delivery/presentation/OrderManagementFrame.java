
package com.delivery.presentation;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Objects;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import com.delivery.domain.OrderStatus;
import com.delivery.domain.PaymentStatus;
import com.delivery.domain.Role;
import com.delivery.domain.User;

import com.delivery.persistence.OrderRepository;
import com.delivery.service.DriverAssignmentService;
import com.delivery.service.DriverSelectionStrategy;
import com.delivery.service.FastestDriverStrategy;
import com.delivery.service.NearestDriverStrategy;
import com.delivery.service.OrderStatusService;
import com.delivery.service.PaymentService;

/**
 * Provides the manager's order management interface.
 *
 * <p>Managers can assign drivers, update order statuses,
 * register pending cash payments, confirm receipt of cash,
 * and check payment statuses.</p>
 */
public class OrderManagementFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    /** Currently authenticated manager. */
    private final User currentUser;

    /** Handles order status transitions. */
    private final OrderStatusService orderStatusService;

    /** Handles driver assignment operations. */
    private final DriverAssignmentService driverAssignmentService;

    /** Handles cash payment operations. */
    private final PaymentService paymentService;

    /** Repository used to find order owners. */
    private final OrderRepository orderRepository;

    /** Order identifier input. */
    private final JTextField orderIdField;

    /** Driver selection strategy. */
    private final JComboBox<String> strategyBox;

    /** New order status selection. */
    private final JComboBox<OrderStatus> statusBox;

    /** Cash payment amount input. */
    private final JTextField paymentAmountField;

    /**
     * Creates the manager's order management window.
     *
     * <p>This constructor is preserved for compatibility
     * with existing LoginFrame calls.</p>
     *
     * @param currentUser authenticated manager
     * @param orderStatusService order status service
     * @param driverAssignmentService driver assignment service
     */
    public OrderManagementFrame(
            User currentUser,
            OrderStatusService orderStatusService,
            DriverAssignmentService driverAssignmentService) {

        this(
                currentUser,
                orderStatusService,
                driverAssignmentService,
                new PaymentService(),
                new OrderRepository()
        );
    }

    /**
     * Creates an order management window with injected services.
     *
     * @param currentUser authenticated manager
     * @param orderStatusService order status service
     * @param driverAssignmentService driver assignment service
     * @param paymentService cash payment service
     * @param orderRepository order repository
     */
    public OrderManagementFrame(
            User currentUser,
            OrderStatusService orderStatusService,
            DriverAssignmentService driverAssignmentService,
            PaymentService paymentService,
            OrderRepository orderRepository) {

        this.currentUser = Objects.requireNonNull(
                currentUser,
                "User cannot be null"
        );

        this.orderStatusService = Objects.requireNonNull(
                orderStatusService,
                "OrderStatusService cannot be null"
        );

        this.driverAssignmentService = Objects.requireNonNull(
                driverAssignmentService,
                "DriverAssignmentService cannot be null"
        );

        this.paymentService = Objects.requireNonNull(
                paymentService,
                "PaymentService cannot be null"
        );

        this.orderRepository = Objects.requireNonNull(
                orderRepository,
                "OrderRepository cannot be null"
        );

        if (currentUser.getRole() != Role.MANAGER) {
            throw new IllegalArgumentException(
                    "Only managers can access order management"
            );
        }

        setTitle("Smart Food Delivery - Order Management");
        setSize(650, 430);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        orderIdField = new JTextField(15);
        paymentAmountField = new JTextField(15);

        strategyBox = new JComboBox<>(
                new String[] {
                        "Nearest Driver",
                        "Fastest Driver"
                }
        );

        statusBox = new JComboBox<>(OrderStatus.values());

        // Order and driver management form
        JPanel orderPanel = new JPanel(
                new GridLayout(3, 2, 10, 15)
        );

        orderPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "Order Management"
                )
        );

        orderPanel.add(new JLabel("Order ID:"));
        orderPanel.add(orderIdField);

        orderPanel.add(
                new JLabel("Driver Selection Strategy:")
        );
        orderPanel.add(strategyBox);

        orderPanel.add(new JLabel("New Order Status:"));
        orderPanel.add(statusBox);

        JButton assignButton =
                new JButton("Assign Driver");

        JButton updateButton =
                new JButton("Update Status");

        JPanel orderButtonPanel =
                new JPanel(new FlowLayout());

        orderButtonPanel.add(assignButton);
        orderButtonPanel.add(updateButton);

        // Cash payment management form
        JPanel paymentPanel = new JPanel(
                new BorderLayout(10, 10)
        );

        paymentPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "Cash Payment Management"
                )
        );

        JPanel paymentFields = new JPanel(
                new GridLayout(1, 2, 10, 10)
        );

        paymentFields.add(
                new JLabel("Cash Payment Amount:")
        );

        paymentFields.add(paymentAmountField);

        JButton registerPaymentButton =
                new JButton("Register Cash");

        JButton confirmPaymentButton =
                new JButton("Confirm Cash Received");

        JButton checkPaymentButton =
                new JButton("Check Payment Status");

        JPanel paymentButtonPanel =
                new JPanel(new FlowLayout());

        paymentButtonPanel.add(registerPaymentButton);
        paymentButtonPanel.add(confirmPaymentButton);
        paymentButtonPanel.add(checkPaymentButton);

        paymentPanel.add(
                paymentFields,
                BorderLayout.NORTH
        );

        paymentPanel.add(
                paymentButtonPanel,
                BorderLayout.CENTER
        );

        // Main layout
        JPanel mainPanel = new JPanel(
                new BorderLayout(10, 15)
        );

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        20, 20, 20, 20
                )
        );

        JPanel topPanel = new JPanel(
                new BorderLayout(5, 5)
        );

        topPanel.add(
                orderPanel,
                BorderLayout.CENTER
        );

        topPanel.add(
                orderButtonPanel,
                BorderLayout.SOUTH
        );

        mainPanel.add(
                topPanel,
                BorderLayout.NORTH
        );

        mainPanel.add(
                paymentPanel,
                BorderLayout.CENTER
        );

        add(mainPanel);

        // Order operations
        assignButton.addActionListener(
                e -> assignDriver()
        );

        updateButton.addActionListener(
                e -> updateStatus()
        );

        // Payment operations
        registerPaymentButton.addActionListener(
                e -> registerCashPayment()
        );

        confirmPaymentButton.addActionListener(
                e -> confirmCashPayment()
        );

        checkPaymentButton.addActionListener(
                e -> checkPaymentStatus()
        );
    }

    /**
     * Reads and validates the order identifier.
     *
     * @return positive order identifier
     * @throws IllegalArgumentException if input is invalid
     */
    private int readOrderId() {

        int orderId;

        try {
            orderId = Integer.parseInt(
                    orderIdField.getText().trim()
            );

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Please enter a valid Order ID."
            );
        }

        if (orderId <= 0) {
            throw new IllegalArgumentException(
                    "Order ID must be positive."
            );
        }

        return orderId;
    }

    /**
     * Reads and validates the cash payment amount.
     *
     * @return positive payment amount
     * @throws IllegalArgumentException if amount is invalid
     */
    private BigDecimal readPaymentAmount() {

        String text = paymentAmountField.getText().trim();

        if (text.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please enter a payment amount."
            );
        }

        BigDecimal amount;

        try {
            amount = new BigDecimal(text);

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Please enter a valid payment amount."
            );
        }

        if (amount.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Payment amount must be positive."
            );
        }

        if (amount.scale() > 2) {
            throw new IllegalArgumentException(
                    "Payment amount cannot have more than "
                    + "two decimal places."
            );
        }

        return amount;
    }

    /**
     * Assigns an available driver using the selected strategy.
     */
    private void assignDriver() {

        try {
            int orderId = readOrderId();

            DriverSelectionStrategy strategy =
                    strategyBox.getSelectedIndex() == 0
                            ? new NearestDriverStrategy()
                            : new FastestDriverStrategy();

            int driverId =
                    driverAssignmentService.assignDriver(
                            orderId,
                            strategy
                    );

            JOptionPane.showMessageDialog(
                    this,
                    "Driver assigned successfully!\n"
                    + "Order ID: " + orderId
                    + "\nDriver ID: " + driverId,
                    "Assignment Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (IllegalArgumentException
                | IllegalStateException e) {

            showError(
                    e.getMessage(),
                    "Assignment Failed"
            );
        }
    }

    /**
     * Updates an order through a valid status transition.
     */
    private void updateStatus() {

        try {
            int orderId = readOrderId();

            int customerId =
                    findOrderCustomerId(orderId);

            if (customerId <= 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Order not found.",
                        "Update Rejected",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            OrderStatus selectedStatus =
                    (OrderStatus) statusBox.getSelectedItem();

            boolean updated =
                    orderStatusService.updateOrderStatus(
                            orderId,
                            customerId,
                            selectedStatus
                    );

            JOptionPane.showMessageDialog(
                    this,
                    updated
                            ? "Order status updated to "
                                    + selectedStatus
                            : "Invalid status transition "
                                    + "or order unavailable.",
                    updated
                            ? "Update Successful"
                            : "Update Rejected",
                    updated
                            ? JOptionPane.INFORMATION_MESSAGE
                            : JOptionPane.WARNING_MESSAGE
            );

        } catch (IllegalArgumentException
                | IllegalStateException e) {

            showError(
                    e.getMessage(),
                    "Status Update Failed"
            );
        }
    }

    /**
     * Registers a pending cash payment for an order.
     *
     * <p>The amount must match the order's final total.
     * Registering a payment does not mark it as paid.</p>
     */
    private void registerCashPayment() {

        try {
            int orderId = readOrderId();
            BigDecimal amount = readPaymentAmount();

            boolean registered =
                    paymentService.registerCashPayment(
                            orderId,
                            amount
                    );

            if (registered) {

                JOptionPane.showMessageDialog(
                        this,
                        "Cash payment registered successfully!\n"
                        + "Order ID: " + orderId
                        + "\nAmount: "
                        + amount.toPlainString()
                        + "\nPayment Method: CASH"
                        + "\nPayment Status: PENDING",
                        "Payment Registered",
                        JOptionPane.INFORMATION_MESSAGE
                );

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Cash payment registration rejected.\n"
                        + "Check the Order ID and amount.\n"
                        + "The order may be cancelled, "
                        + "or a payment may already exist.",
                        "Payment Rejected",
                        JOptionPane.WARNING_MESSAGE
                );
            }

        } catch (IllegalArgumentException
                | IllegalStateException e) {

            showError(
                    e.getMessage(),
                    "Payment Registration Failed"
            );
        }
    }

    /**
     * Confirms that the cash payment was physically received.
     *
     * <p>Only existing pending cash payments may be
     * confirmed. Repeated confirmations are rejected.</p>
     */
    private void confirmCashPayment() {

        try {
            int orderId = readOrderId();

            int confirmation =
                    JOptionPane.showConfirmDialog(
                            this,
                            "Confirm that cash was physically "
                            + "received for Order #"
                            + orderId + "?",
                            "Confirm Cash Receipt",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.WARNING_MESSAGE
                    );

            if (confirmation != JOptionPane.YES_OPTION) {
                return;
            }

            boolean confirmed =
                    paymentService.confirmCashPayment(
                            orderId
                    );

            if (confirmed) {

                JOptionPane.showMessageDialog(
                        this,
                        "Cash payment confirmed!\n"
                        + "Order ID: " + orderId
                        + "\nPayment Status: PAID",
                        "Payment Successful",
                        JOptionPane.INFORMATION_MESSAGE
                );

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Unable to confirm cash payment.\n"
                        + "The payment may not exist, "
                        + "may already be PAID, "
                        + "or the order may be cancelled.",
                        "Confirmation Rejected",
                        JOptionPane.WARNING_MESSAGE
                );
            }

        } catch (IllegalArgumentException
                | IllegalStateException e) {

            showError(
                    e.getMessage(),
                    "Cash Confirmation Failed"
            );
        }
    }

    /**
     * Displays the current payment status for an order.
     */
    private void checkPaymentStatus() {

        try {
            int orderId = readOrderId();

            PaymentStatus status =
                    paymentService.getPaymentStatus(
                            orderId
                    );

            if (status == null) {

                JOptionPane.showMessageDialog(
                        this,
                        "No payment record found for Order #"
                        + orderId,
                        "Payment Not Found",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Order ID: " + orderId
                    + "\nPayment Method: CASH"
                    + "\nPayment Status: " + status,
                    "Payment Information",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (IllegalArgumentException
                | IllegalStateException e) {

            showError(
                    e.getMessage(),
                    "Payment Status Error"
            );
        }
    }

    /**
     * Finds the customer associated with an order.
     *
     * @param orderId order identifier
     * @return customer identifier, or zero if absent
     * @throws IllegalStateException if database access fails
     */
    private int findOrderCustomerId(int orderId) {

        try {
            return orderRepository.findCustomerIdByOrderId(
                    orderId
            );

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to find the order customer",
                    e
            );
        }
    }

    /**
     * Displays an error message.
     *
     * @param message message text
     * @param title dialog title
     */
    private void showError(
            String message,
            String title) {

        JOptionPane.showMessageDialog(
                this,
                message,
                title,
                JOptionPane.ERROR_MESSAGE
        );
    }
}
