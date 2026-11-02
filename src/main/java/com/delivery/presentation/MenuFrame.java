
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
 * Provides the menu frame component of the
 * Smart Food Delivery Management System.
 */
public class MenuFrame extends JFrame {

    private static final long serialVersionUID = 1L;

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

    /**
     * Creates the menu frame for testing.
     *
     * @param restaurantId restaurant identifier
     */
    public MenuFrame(int restaurantId) {
        this(restaurantId, null);
    }

    /**
     * Creates a menu frame for a user.
     *
     * @param restaurantId restaurant identifier
     * @param user current user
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

    /**
     * Creates a menu frame with a shared order service.
     *
     * @param restaurantId restaurant identifier
     * @param user current user
     * @param orderService order service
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
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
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

        cartPanel.add(cartTitle, BorderLayout.NORTH);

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

        mainPanel.add(titleLabel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);

        addButton.addActionListener(e -> addToCart());
        removeButton.addActionListener(e -> removeFromCart());
        placeOrderButton.addActionListener(e -> placeOrder());
        cancelOrderButton.addActionListener(e -> cancelOrder());

        boolean isCustomer =
                currentUser != null
                && currentUser.getRole() == Role.CUSTOMER;

        addButton.setEnabled(isCustomer);
        removeButton.setEnabled(isCustomer);
        placeOrderButton.setEnabled(isCustomer);
        cancelOrderButton.setEnabled(isCustomer);

        loadAvailableMenuItems();
    }

    /**
     * Loads available menu items from PostgreSQL.
     */
    private void loadAvailableMenuItems() {
        try {
            availableItems =
                    menuService.getAvailableMenuItems(restaurantId);

            menuListModel.clear();

            for (MenuItem item : availableItems) {
                String menuText =
                        item.getName()
                        + " - "
                        + String.format("%.2f", item.getPrice());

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

    /**
     * Adds the selected menu item to the cart.
     */
    private void addToCart() {

        int selectedIndex = menuList.getSelectedIndex();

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

    /**
     * Removes the selected cart item.
     */
    private void removeFromCart() {

        int selectedIndex = cartList.getSelectedIndex();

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

    /**
     * Refreshes the cart and food subtotal.
     */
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

    /**
     * Places an order after validating delivery information.
     */

    /**
     * Places an order with distance-based delivery pricing.
     * Displays the delivery fee and final total before confirmation.
     */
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

        JTextField zoneField = new JTextField(20);
        JTextField addressField = new JTextField(25);
        JTextField distanceField = new JTextField(10);

        JPanel deliveryPanel = new JPanel(
                new GridLayout(6, 1, 5, 5)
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

        deliveryPanel.add(
                new JLabel("Delivery Distance (km):")
        );
        deliveryPanel.add(distanceField);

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

        String deliveryZone = zoneField.getText().trim();
        String deliveryAddress = addressField.getText().trim();
        String distanceText = distanceField.getText().trim();

        try {
            if (distanceText.isEmpty()) {
                throw new IllegalArgumentException(
                        "Please enter the delivery distance."
                );
            }

            java.math.BigDecimal distanceKm;

            try {
                distanceKm = new java.math.BigDecimal(
                        distanceText
                );
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(
                        "Please enter a valid delivery distance."
                );
            }

            if (distanceKm.signum() < 0) {
                throw new IllegalArgumentException(
                        "Delivery distance cannot be negative."
                );
            }

            Order order = new Order(
                    currentUser.getId(),
                    restaurantId,
                    new ArrayList<>(cartItems)
            );

            com.delivery.service.DeliveryCostService
                    deliveryCostService =
                    new com.delivery.service.DeliveryCostService();

            java.math.BigDecimal foodTotal =
                    java.math.BigDecimal.valueOf(order.getTotal())
                            .setScale(
                                    2,
                                    java.math.RoundingMode.HALF_UP
                            );

            java.math.BigDecimal deliveryFee =
                    deliveryCostService.calculateDeliveryFee(
                            distanceKm
                    );

            java.math.BigDecimal finalTotal =
                    foodTotal.add(deliveryFee);

            String billDetails =
                    "Food Total: " + foodTotal.toPlainString()
                    + "\nDelivery Distance: "
                    + distanceKm.toPlainString() + " km"
                    + "\nDelivery Fee: "
                    + deliveryFee.toPlainString()
                    + "\nFinal Total: "
                    + finalTotal.toPlainString();

            int confirmation =
                    JOptionPane.showConfirmDialog(
                            this,
                            "Confirm order?\n\n"
                            + billDetails
                            + "\n\nDelivery Zone: "
                            + deliveryZone
                            + "\nDelivery Address: "
                            + deliveryAddress,
                            "Confirm Order",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.QUESTION_MESSAGE
                    );

            if (confirmation != JOptionPane.YES_OPTION) {
                return;
            }

            // Use the Sprint 4 method with delivery distance.
            int savedOrderId = orderService.createOrder(
                    order,
                    deliveryZone,
                    deliveryAddress,
                    distanceKm
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Order placed successfully!\n"
                    + "Order ID: " + savedOrderId
                    + "\nStatus: PENDING\n\n"
                    + billDetails,
                    "Order Placed",
                    JOptionPane.INFORMATION_MESSAGE
            );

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


    /**
     * Cancels a customer's own pending order.
     */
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
