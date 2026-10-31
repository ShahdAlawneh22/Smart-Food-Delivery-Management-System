
package com.delivery.presentation;

import java.awt.BorderLayout;
import java.awt.Font;
import java.util.List;
import java.util.Objects;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

import com.delivery.domain.Restaurant;
import com.delivery.domain.User;
import com.delivery.service.OrderService;
import com.delivery.service.RestaurantService;

/**
 * Provides the restaurant frame component of the Smart Food Delivery Management System.
 */
public class RestaurantFrame extends JFrame {

    /** Holds the restaurant Service used by this frame. */
    private final RestaurantService restaurantService;

    /** Holds the restaurant List Model used by this frame. */
    private final DefaultListModel<String> restaurantListModel;
    /** Holds the restaurant List used by this frame. */
    private final JList<String> restaurantList;

    /** Holds the available Restaurants used by this frame. */
    private List<Restaurant> availableRestaurants;

    // Currently logged-in user
    /** Holds the current User used by this frame. */
    private final User currentUser;

    // Shared order service for customer notifications
    /** Holds the order Service used by this frame. */
    private final OrderService orderService;

    // Constructor used by existing test launcher
    /**
     * Creates a restaurant frame instance.
     */
    public RestaurantFrame() {
        this(null, new OrderService());
    }

    // Constructor for compatibility with existing code
    /**
     * Creates a restaurant frame instance.
     *
     * @param user the user value
     */
    public RestaurantFrame(User user) {
        this(user, new OrderService());
    }

    // Constructor for shared OrderService
    /**
     * Creates a restaurant frame instance.
     *
     * @param user the user value
     * @param orderService the order service value
     */
    public RestaurantFrame(User user, OrderService orderService) {

        this.currentUser = user;

        this.orderService = Objects.requireNonNull(
                orderService,
                "OrderService cannot be null"
        );

        restaurantService = new RestaurantService();

        restaurantListModel = new DefaultListModel<>();
        restaurantList = new JList<>(restaurantListModel);

        setTitle("Available Restaurants");
        setSize(450, 350);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JLabel lblTitle = new JLabel(
                "Available Restaurants",
                SwingConstants.CENTER
        );

        lblTitle.setFont(
                new Font("Arial", Font.BOLD, 20)
        );

        restaurantList.setFont(
                new Font("Arial", Font.PLAIN, 16)
        );

        JPanel panel = new JPanel(
                new BorderLayout(10, 10)
        );

        panel.setBorder(
                BorderFactory.createEmptyBorder(
                        20, 20, 20, 20
                )
        );

        panel.add(
                lblTitle,
                BorderLayout.NORTH
        );

        panel.add(
                new JScrollPane(restaurantList),
                BorderLayout.CENTER
        );

        add(panel, BorderLayout.CENTER);

        // Open restaurant menu on double click
        restaurantList.addMouseListener(
                new java.awt.event.MouseAdapter() {
                    /**
                     * Performs the mouse clicked operation.
                     *
                     * @param e the e value
                     */

                    @Override
                    public void mouseClicked(
                            java.awt.event.MouseEvent e) {

                        if (e.getClickCount() == 2) {
                            openMenu();
                        }
                    }
                }
        );

        loadAvailableRestaurants();
    }

    // Load restaurants from the database
    private void loadAvailableRestaurants() {

        availableRestaurants =
                restaurantService.getAvailableRestaurants();

        restaurantListModel.clear();

        for (Restaurant restaurant : availableRestaurants) {
            restaurantListModel.addElement(
                    restaurant.getName()
            );
        }

        if (availableRestaurants.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "No restaurants are currently open."
            );
        }
    }

    // Open the selected restaurant menu
    private void openMenu() {

        int selectedIndex =
                restaurantList.getSelectedIndex();

        if (selectedIndex == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a restaurant."
            );
            return;
        }

        Restaurant selectedRestaurant =
                availableRestaurants.get(selectedIndex);

        int restaurantId = selectedRestaurant.getId();

        // Pass the logged-in user and shared OrderService
        MenuFrame menuFrame = new MenuFrame(
                restaurantId,
                currentUser,
                orderService
        );

        menuFrame.setVisible(true);
    }
}
