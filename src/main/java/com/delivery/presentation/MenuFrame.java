
package com.delivery.presentation;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;

import com.delivery.domain.MenuItem;
import com.delivery.domain.Order;
import com.delivery.domain.OrderItem;
import com.delivery.domain.Role;
import com.delivery.domain.User;

import com.delivery.persistence.OrderRepository;
import com.delivery.persistence.RestaurantRepository;

import com.delivery.service.MenuService;
import com.delivery.service.NotificationConfiguration;
import com.delivery.service.OrderService;

/**
 * Provides the menu frame component of the Smart Food Delivery Management System.
 */
public class MenuFrame extends JFrame {

    /** Holds the menu Service used by this frame. */
    private final MenuService menuService;
    /** Holds the order Service used by this frame. */
    private final OrderService orderService;

    /** Holds the restaurant Id used by this frame. */
    private final int restaurantId;
    /** Holds the current User used by this frame. */
    private final User currentUser;

    /** Holds the menu List Model used by this frame. */
    private final DefaultListModel<String> menuListModel;
    /** Holds the cart List Model used by this frame. */
    private final DefaultListModel<String> cartListModel;

    /** Holds the menu List used by this frame. */
    private final JList<String> menuList;
    /** Holds the cart List used by this frame. */
    private final JList<String> cartList;

    /** Holds the quantity Spinner used by this frame. */
    private final JSpinner quantitySpinner;
    /** Holds the total Label used by this frame. */
    private final JLabel totalLabel;

    /** Holds the available Items used by this frame. */
    private List<MenuItem> availableItems;
    /** Holds the cart Items used by this frame. */
    private final List<OrderItem> cartItems;

    // Constructor for existing test launcher
    /**
     * Creates a menu frame instance.
     *
     * @param restaurantId the restaurant id value
     */
    public MenuFrame(int restaurantId) {
        this(restaurantId, null);
    }

    // Constructor for compatibility with existing code
    /**
     * Creates a menu frame instance.
     *
     * @param restaurantId the restaurant id value
     * @param user the user value
     */
    public MenuFrame(int restaurantId, User user) {
        this(
                restaurantId,
                user,
                new OrderService(
                        new OrderRepository(),
                        new RestaurantRepository(),
                        NotificationConfiguration.createEmailPublisher()
                )
        );
    }

    // Constructor using the shared OrderService
    /**
     * Creates a menu frame instance.
     *
     * @param restaurantId the restaurant id value
     * @param user the user value
     * @param orderService the order service value
     */
    public MenuFrame(
            int restaurantId,
            User user,
            OrderService orderService) {

        this.restaurantId = restaurantId;
        this.currentUser = user;

        this.orderService = Objects.requireNonNull(
                orderService,
                "OrderService cannot be null"
        );

        menuService = new MenuService();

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
        setSize(800, 680);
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

        // Button events
        addButton.addActionListener(
                e -> addToCart()
        );

        removeButton.addActionListener(
                e -> removeFromCart()
        );

        placeOrderButton.addActionListener(
                e -> placeOrder()
        );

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

    // Load available menu items from PostgreSQL
    private void loadAvailableMenuItems() {

        try {

            availableItems =
                    menuService.getAvailableMenuItems(
                            restaurantId
                    );

            menuListModel.clear();

            for (MenuItem item : availableItems) {

                String menuText =
                        item.getName()
                        + " - "
                        + String.format(
                                "%.2f",
                                item.getPrice()
                        );

                menuListModel.addElement(menuText);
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

    // Add an item to the cart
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

    // Remove an item from the cart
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

    // Update cart display and total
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

    // US2.1 + US2.3 - Place order with delivery policies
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

        // Ask customer for delivery information
        JTextField zoneField = new JTextField(20);
        JTextField addressField = new JTextField(25);

        JPanel deliveryPanel = new JPanel(
                new GridLayout(4, 1, 5, 5)
        );

        deliveryPanel.add(
                new JLabel("Delivery Zone (e.g. Nablus):")
        );

        deliveryPanel.add(zoneField);

        deliveryPanel.add(
                new JLabel(
                        "Delivery Address "
                        + "(e.g. Rafidia Street, Building 12):"
                )
        );

        deliveryPanel.add(addressField);

        int deliveryChoice =
                JOptionPane.showConfirmDialog(
                        this,
                        deliveryPanel,
                        "Delivery Information",
                        JOptionPane.OK_CANCEL_OPTION,
                        JOptionPane.QUESTION_MESSAGE
                );

        if (deliveryChoice != JOptionPane.OK_OPTION) {
            return;
        }

        String deliveryZone =
                zoneField.getText().trim();

        String deliveryAddress =
                addressField.getText().trim();

        try {

            // Create the order object
            Order order = new Order(
                    currentUser.getId(),
                    restaurantId,
                    new ArrayList<>(cartItems)
            );

            // Confirm total and delivery information
            String confirmationMessage =
                    "Confirm order?\n"
                    + "Total: "
                    + String.format("%.2f", order.getTotal())
                    + "\nDelivery Zone: "
                    + deliveryZone
                    + "\nDelivery Address: "
                    + deliveryAddress;

            int confirmation =
                    JOptionPane.showConfirmDialog(
                            this,
                            confirmationMessage,
                            "Confirm Order",
                            JOptionPane.YES_NO_OPTION
                    );

            if (confirmation != JOptionPane.YES_OPTION) {
                return;
            }

            // US2.3 - Validate and save order
            int savedOrderId =
                    orderService.createOrder(
                            order,
                            deliveryZone,
                            deliveryAddress
                    );

            JOptionPane.showMessageDialog(
                    this,
                    "Order placed successfully!\n"
                    + "Order ID: "
                    + savedOrderId
                    + "\nStatus: PENDING"
                    + "\nTotal: "
                    + String.format(
                            "%.2f",
                            order.getTotal()
                    )
                    + "\nDelivery Zone: "
                    + deliveryZone
                    + "\nDelivery Address: "
                    + deliveryAddress,
                    "Order Confirmed",
                    JOptionPane.INFORMATION_MESSAGE
            );

            // Clear cart only after successful saving
            cartItems.clear();
            refreshCart();

        } catch (IllegalArgumentException
                | IllegalStateException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Order Rejected",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // US2.4 - Cancel a customer's own pending order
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
