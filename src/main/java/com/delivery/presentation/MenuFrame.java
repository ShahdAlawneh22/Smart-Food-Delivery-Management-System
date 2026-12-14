
package com.delivery.presentation;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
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
import javax.swing.WindowConstants;

import com.delivery.domain.MenuItem;
import com.delivery.domain.Order;
import com.delivery.domain.OrderItem;
import com.delivery.domain.OrderType;
import com.delivery.domain.StandardOrder;
import com.delivery.domain.ExpressOrder;
import com.delivery.domain.ScheduledOrder;
import com.delivery.domain.Role;
import com.delivery.domain.User;

import com.delivery.persistence.OrderRepository;
import com.delivery.persistence.RestaurantRepository;

import com.delivery.service.DeliveryCostService;
import com.delivery.service.ExpressPricingStrategy;
import com.delivery.service.MenuService;
import com.delivery.service.NormalPricingStrategy;
import com.delivery.service.NotificationConfiguration;
import com.delivery.service.OrderService;
import com.delivery.service.PeakHourPricingStrategy;
import com.delivery.service.PricingService;
import com.delivery.service.PricingStrategy;
import com.delivery.service.PromotionalPricingStrategy;

/**
 * Provides the restaurant menu and customer ordering interface.
 *
 * <p>Customers can browse menu items, manage their cart,
 * place orders with distance-based delivery costs and
 * dynamic pricing, and cancel eligible pending orders.</p>
 *
 * <p>Supports Sprint 2 through Sprint 5 customer ordering features.</p>
 */
public class MenuFrame extends JFrame {

    private static final long serialVersionUID = 1L;


    /** Service responsible for retrieving menu items. */
    private final MenuService menuService;

    /** Service responsible for order operations. */
    private final OrderService orderService;

    /** Identifier of the selected restaurant. */
    private final int restaurantId;

    /** Currently authenticated user. */
    private final User currentUser;

    /** Model containing displayed menu items. */
    private final DefaultListModel<String> menuListModel;

    /** Model containing displayed cart items. */
    private final DefaultListModel<String> cartListModel;

    /** List displaying available menu items. */
    private final JList<String> menuList;

    /** List displaying the shopping cart. */
    private final JList<String> cartList;

    /** Input used to select item quantity. */
    private final JSpinner quantitySpinner;

    /** Label displaying the food subtotal. */
    private final JLabel totalLabel;

    /** Available items for the selected restaurant. */
    private List<MenuItem> availableItems;

    /** Items currently added to the shopping cart. */
    private final List<OrderItem> cartItems;

    /**
     * Creates a menu frame for testing.
     *
     * @param restaurantId the restaurant identifier
     */
    public MenuFrame(int restaurantId) {
        this(restaurantId, null);
    }

    /**
     * Creates a menu frame for a specific user.
     *
     * @param restaurantId the restaurant identifier
     * @param user the current user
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
     * Creates a menu frame with an existing order service.
     *
     * @param restaurantId the restaurant identifier
     * @param user the current user
     * @param orderService the order service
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
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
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

        // Shopping cart panel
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

        // Button event handlers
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

    /**
     * Loads available restaurant menu items.
     */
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

    /**
     * Adds the selected item and quantity to the cart.
     */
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

    /**
     * Removes the selected item from the cart.
     */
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

    /**
     * Refreshes the cart list and original food subtotal.
     *
     * <p>The final price, including dynamic pricing and
     * delivery charges, is shown during order confirmation.</p>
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
                String.format(
                        "Total: %.2f",
                        total
                )
        );
    }

    /**
     * Selects the pricing strategy chosen by the customer.
     *
     * @param selectedIndex index of the pricing option
     * @return the corresponding pricing strategy
     * @throws IllegalArgumentException if the index is invalid
     */
    private PricingStrategy selectPricingStrategy(
            int selectedIndex) {

        switch (selectedIndex) {

            case 0:
                return new NormalPricingStrategy();

            case 1:
                return new PeakHourPricingStrategy();

            case 2:
                return new ExpressPricingStrategy();

            case 3:
                return new PromotionalPricingStrategy();

            default:
                throw new IllegalArgumentException(
                        "Invalid pricing strategy selected."
                );
        }
    }

    /**
     * Places an order with dynamic food pricing and
     * distance-based delivery charges.
     *
     * <p>The user selects a pricing strategy, reviews the
     * final bill, and confirms the order before it is saved
     * to PostgreSQL.</p>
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

        // Delivery information
        JTextField zoneField =
                new JTextField(20);

        JTextField addressField =
                new JTextField(25);

        JTextField distanceField =
                new JTextField(10);

        // US4.3 - Dynamic Pricing strategies
        String[] pricingOptions = {

                "Normal Pricing",

                "Peak-Hour Pricing (+20%)",

                "Express Pricing (+30%)",

                "Promotional Pricing (-15%)"
        };

        JComboBox<String> pricingBox =
                new JComboBox<>(pricingOptions);

        String[] orderTypeOptions = {
                "Standard Order",
                "Express Order (+5.00 delivery fee)",
                "Scheduled Order"
        };
        JComboBox<String> orderTypeBox =
                new JComboBox<>(orderTypeOptions);
        JTextField scheduledTimeField = new JTextField(20);
        scheduledTimeField.setToolTipText(
                "Use yyyy-MM-ddTHH:mm, for example 2026-12-01T18:30");

        JPanel deliveryPanel = new JPanel(
                new GridLayout(12, 1, 5, 5)
        );

        deliveryPanel.add(
                new JLabel(
                        "Delivery Zone (e.g. Nablus):"
                )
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

        deliveryPanel.add(new JLabel("Order Type:"));
        deliveryPanel.add(orderTypeBox);

        deliveryPanel.add(new JLabel(
                "Scheduled Delivery Time (yyyy-MM-ddTHH:mm):"));
        deliveryPanel.add(scheduledTimeField);

        deliveryPanel.add(
                new JLabel("Food Pricing Strategy:")
        );

        deliveryPanel.add(pricingBox);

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

        String distanceText =
                distanceField.getText().trim();

        try {

            if (distanceText.isEmpty()) {

                throw new IllegalArgumentException(
                        "Please enter the delivery distance."
                );
            }

            BigDecimal distanceKm;

            try {

                distanceKm = new BigDecimal(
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

            PricingStrategy selectedStrategy =
                    selectPricingStrategy(
                            pricingBox.getSelectedIndex()
                    );

            String strategyName =
                    (String) pricingBox.getSelectedItem();

            List<OrderItem> selectedItems =
                    new ArrayList<>(cartItems);
            Order order;
            OrderType selectedOrderType =
                    OrderType.values()[orderTypeBox.getSelectedIndex()];

            switch (selectedOrderType) {
                case STANDARD -> order = new StandardOrder(
                        currentUser.getId(), restaurantId, selectedItems);
                case EXPRESS -> order = new ExpressOrder(
                        currentUser.getId(), restaurantId, selectedItems);
                case SCHEDULED -> {
                    LocalDateTime scheduledTime;
                    try {
                        scheduledTime = LocalDateTime.parse(
                                scheduledTimeField.getText().trim());
                    } catch (DateTimeParseException e) {
                        throw new IllegalArgumentException(
                                "Enter scheduled time as yyyy-MM-ddTHH:mm, "
                                + "for example 2026-12-01T18:30.");
                    }
                    order = new ScheduledOrder(
                            currentUser.getId(), restaurantId,
                            selectedItems, scheduledTime);
                }
                default -> throw new IllegalArgumentException(
                        "Please select a supported order type.");
            }

            // Original food subtotal
            BigDecimal foodTotal =
                    BigDecimal.valueOf(
                            order.getTotal()
                    ).setScale(
                            2,
                            RoundingMode.HALF_UP
                    );

            // Dynamic pricing adjustment
            PricingService pricingService =
                    new PricingService();

            BigDecimal adjustedFoodTotal =
                    pricingService.calculateFoodPrice(
                            foodTotal,
                            selectedStrategy
                    );

            // Distance-based delivery fee
            DeliveryCostService deliveryCostService =
                    new DeliveryCostService();

            BigDecimal deliveryFee =
                    deliveryCostService.calculateDeliveryFee(
                            distanceKm
                    );

            // Final bill
            BigDecimal finalTotal =
                    adjustedFoodTotal
                            .add(deliveryFee)
                            .add(order.getExpressFee())
                            .setScale(2, RoundingMode.HALF_UP);

            BigDecimal pricingAdjustment =
                    adjustedFoodTotal.subtract(
                            foodTotal
                    ).setScale(
                            2,
                            RoundingMode.HALF_UP
                    );

            // Bill displayed before confirmation
            String billDetails =
                    "Order Type: "
                    + order.getOrderType().name()
                    + (order.getScheduledDeliveryTime() == null
                            ? ""
                            : "\nScheduled Delivery: "
                                    + order.getScheduledDeliveryTime())
                    + "\n\nPricing Strategy: "
                    + strategyName

                    + "\n\nOriginal Food Total: "
                    + foodTotal.toPlainString()

                    + "\nPricing Adjustment: "
                    + pricingAdjustment.toPlainString()

                    + "\nAdjusted Food Total: "
                    + adjustedFoodTotal.toPlainString()

                    + "\nDelivery Distance: "
                    + distanceKm.toPlainString()
                    + " km"

                    + "\nDelivery Fee: "
                    + deliveryFee.toPlainString()

                    + "\nExpress Delivery Fee: "
                    + order.getExpressFee().toPlainString()

                    + "\n---------------------------"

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

            /*
             * US4.3 - The service applies the selected
             * pricing strategy and saves the final amount.
             */
            int savedOrderId =
                    orderService.createOrder(
                            order,
                            deliveryZone,
                            deliveryAddress,
                            distanceKm,
                            selectedStrategy
                    );

            if (savedOrderId <= 0) {

                throw new IllegalStateException(
                        "Unable to save the order."
                );
            }

            JOptionPane.showMessageDialog(
                    this,

                    "Order placed successfully!\n"

                    + "Order ID: "
                    + savedOrderId

                    + "\nStatus: PENDING\n\n"

                    + billDetails,

                    "Order Placed",

                    JOptionPane.INFORMATION_MESSAGE
            );

            // Clear cart after successful order placement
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
     * Cancels the current customer's own pending order.
     *
     * <p>An order may be cancelled only if it belongs to
     * the current customer and its status is PENDING.</p>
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

                        "Unable to cancel Order #"
                        + orderId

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
