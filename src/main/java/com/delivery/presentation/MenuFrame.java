
package com.delivery.presentation;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;

import com.delivery.domain.MenuItem;
import com.delivery.domain.Order;
import com.delivery.domain.OrderItem;
import com.delivery.domain.Role;
import com.delivery.domain.User;
import com.delivery.service.MenuService;
import com.delivery.service.OrderService;

public class MenuFrame extends JFrame {

    private final MenuService menuService;
    private final OrderService orderService;

    private final int restaurantId;
    private final User currentUser;

    private final DefaultListModel<String> menuListModel;
    private final DefaultListModel<String> cartListModel;

    private final JList<String> menuList;
    private final JList<String> cartList;

    private final JSpinner quantitySpinner;
    private final JLabel totalLabel;

    private List<MenuItem> availableItems;
    private final List<OrderItem> cartItems;

    // Keep compatibility with existing launchers
    public MenuFrame(int restaurantId) {
        this(restaurantId, null);
    }

    public MenuFrame(int restaurantId, User user) {
        this.restaurantId = restaurantId;
        this.currentUser = user;

        menuService = new MenuService();
        orderService = new OrderService();

        menuListModel = new DefaultListModel<>();
        cartListModel = new DefaultListModel<>();

        menuList = new JList<>(menuListModel);
        cartList = new JList<>(cartListModel);

        quantitySpinner = new JSpinner(
                new SpinnerNumberModel(1, 1, 100, 1)
        );

        totalLabel = new JLabel("Total: 0.00");
        cartItems = new ArrayList<>();
        availableItems = new ArrayList<>();

        setTitle("Restaurant Menu - Place Order");
        setSize(650, 550);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JLabel titleLabel = new JLabel(
                "Available Menu Items",
                SwingConstants.CENTER
        );
        titleLabel.setFont(
                new Font("Arial", Font.BOLD, 20)
        );

        menuList.setFont(
                new Font("Arial", Font.PLAIN, 15)
        );
        cartList.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

        JPanel mainPanel = new JPanel(
                new BorderLayout(10, 10)
        );
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        15, 20, 15, 20
                )
        );

        // Menu selection panel
        JPanel selectionPanel = new JPanel(
                new BorderLayout(5, 5)
        );

        selectionPanel.add(
                new JScrollPane(menuList),
                BorderLayout.CENTER
        );

        JPanel controlsPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER)
        );

        JButton addButton = new JButton("Add to Cart");

        controlsPanel.add(new JLabel("Quantity:"));
        controlsPanel.add(quantitySpinner);
        controlsPanel.add(addButton);

        selectionPanel.add(
                controlsPanel,
                BorderLayout.SOUTH
        );

        // Cart panel
        JPanel cartPanel = new JPanel(
                new BorderLayout(5, 5)
        );

        JLabel cartTitle = new JLabel("Your Cart");
        cartTitle.setFont(
                new Font("Arial", Font.BOLD, 16)
        );

        cartPanel.add(
                cartTitle,
                BorderLayout.NORTH
        );
        cartPanel.add(
                new JScrollPane(cartList),
                BorderLayout.CENTER
        );

        JButton removeButton =
                new JButton("Remove Selected");

        JButton placeOrderButton =
                new JButton("Place Order");

        // New button for Sprint 2 - US2.4
        JButton cancelOrderButton =
                new JButton("Cancel Order");

        JPanel bottomPanel = new JPanel(
                new GridLayout(2, 1, 5, 5)
        );

        JPanel totalPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        totalPanel.add(totalLabel);

        JPanel actionPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER)
        );

        actionPanel.add(removeButton);
        actionPanel.add(placeOrderButton);
        actionPanel.add(cancelOrderButton);

        bottomPanel.add(totalPanel);
        bottomPanel.add(actionPanel);

        JPanel centerPanel = new JPanel(
                new GridLayout(2, 1, 10, 10)
        );

        centerPanel.add(selectionPanel);
        centerPanel.add(cartPanel);

        mainPanel.add(
                titleLabel,
                BorderLayout.NORTH
        );
        mainPanel.add(
                centerPanel,
                BorderLayout.CENTER
        );
        mainPanel.add(
                bottomPanel,
                BorderLayout.SOUTH
        );

        add(mainPanel);

        addButton.addActionListener(
                e -> addToCart()
        );

        removeButton.addActionListener(
                e -> removeFromCart()
        );

        placeOrderButton.addActionListener(
                e -> placeOrder()
        );

        // New cancellation action
        cancelOrderButton.addActionListener(
                e -> cancelOrder()
        );

        boolean isCustomer =
                currentUser != null
                && currentUser.getRole() == Role.CUSTOMER;

        addButton.setEnabled(isCustomer);
        removeButton.setEnabled(isCustomer);
        placeOrderButton.setEnabled(isCustomer);
        cancelOrderButton.setEnabled(isCustomer);

        loadAvailableMenuItems();
    }

    private void loadAvailableMenuItems() {
        try {
            availableItems =
                    menuService.getAvailableMenuItems(
                            restaurantId
                    );

            menuListModel.clear();

            for (MenuItem item : availableItems) {
                menuListModel.addElement(
                        item.getName()
                        + " - "
                        + String.format(
                                "%.2f",
                                item.getPrice()
                        )
                );
            }

        } catch (IllegalStateException e) {
            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Menu Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void addToCart() {
        int selectedIndex =
                menuList.getSelectedIndex();

        if (selectedIndex == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a menu item."
            );
            return;
        }

        MenuItem selectedItem =
                availableItems.get(selectedIndex);

        int quantity =
                (Integer) quantitySpinner.getValue();

        try {
            OrderItem orderItem = new OrderItem(
                    selectedItem,
                    quantity
            );

            cartItems.add(orderItem);
            refreshCart();

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Invalid Item",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void removeFromCart() {
        int selectedIndex =
                cartList.getSelectedIndex();

        if (selectedIndex == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select an item from the cart."
            );
            return;
        }

        cartItems.remove(selectedIndex);
        refreshCart();
    }

    private void refreshCart() {
        cartListModel.clear();

        double total = 0;

        for (OrderItem item : cartItems) {
            String itemText =
                    item.getMenuItem().getName()
                    + " x "
                    + item.getQuantity()
                    + " = "
                    + String.format(
                            "%.2f",
                            item.getSubtotal()
                    );

            cartListModel.addElement(itemText);
            total += item.getSubtotal();
        }

        totalLabel.setText(
                String.format("Total: %.2f", total)
        );
    }

    // US2.1 - Place a Food Order
    private void placeOrder() {

        if (currentUser == null
                || currentUser.getRole() != Role.CUSTOMER) {

            JOptionPane.showMessageDialog(
                    this,
                    "Only logged-in customers can place orders.",
                    "Access Denied",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (cartItems.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please add at least one item to your cart."
            );
            return;
        }

        try {
            Order order = new Order(
                    currentUser.getId(),
                    restaurantId,
                    new ArrayList<>(cartItems)
            );

            int confirmation =
                    JOptionPane.showConfirmDialog(
                            this,
                            String.format(
                                    "Confirm order?\nTotal: %.2f",
                                    order.getTotal()
                            ),
                            "Confirm Order",
                            JOptionPane.YES_NO_OPTION
                    );

            if (confirmation != JOptionPane.YES_OPTION) {
                return;
            }

            int savedOrderId =
                    orderService.createOrder(order);

            JOptionPane.showMessageDialog(
                    this,
                    "Order placed successfully!\n"
                    + "Order ID: " + savedOrderId
                    + "\nTotal: "
                    + String.format(
                            "%.2f",
                            order.getTotal()
                    ),
                    "Order Confirmed",
                    JOptionPane.INFORMATION_MESSAGE
            );

            cartItems.clear();
            refreshCart();

        } catch (IllegalArgumentException
                | IllegalStateException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Order Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // US2.4 - Cancel an Order
    private void cancelOrder() {

        if (currentUser == null
                || currentUser.getRole() != Role.CUSTOMER) {

            JOptionPane.showMessageDialog(
                    this,
                    "Only logged-in customers can cancel orders.",
                    "Access Denied",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String input = JOptionPane.showInputDialog(
                this,
                "Enter the Order ID you want to cancel:",
                "Cancel Order",
                JOptionPane.QUESTION_MESSAGE
        );

        // User closed or cancelled the dialog
        if (input == null) {
            return;
        }

        input = input.trim();

        if (input.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Order ID cannot be empty.",
                    "Invalid Order ID",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int orderId;

        try {
            orderId = Integer.parseInt(input);

            if (orderId <= 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid positive Order ID.",
                    "Invalid Order ID",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        int confirmation =
                JOptionPane.showConfirmDialog(
                        this,
                        "Are you sure you want to cancel Order #"
                                + orderId + "?",
                        "Confirm Cancellation",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE
                );

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            boolean cancelled =
                    orderService.cancelOrder(
                            orderId,
                            currentUser.getId()
                    );

            if (cancelled) {
                JOptionPane.showMessageDialog(
                        this,
                        "Order #" + orderId
                        + " has been cancelled successfully.\n"
                        + "Status: CANCELLED",
                        "Cancellation Successful",
                        JOptionPane.INFORMATION_MESSAGE
                );

            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Unable to cancel Order #" + orderId
                        + ".\nThe order may not exist, "
                        + "may belong to another customer,\n"
                        + "or may no longer be PENDING.",
                        "Cancellation Rejected",
                        JOptionPane.WARNING_MESSAGE
                );
            }

        } catch (IllegalArgumentException
                | IllegalStateException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Cancellation Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
