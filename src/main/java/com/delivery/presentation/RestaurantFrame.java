
package com.delivery.presentation;

import java.awt.BorderLayout;
import java.awt.Font;
import java.util.List;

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
import com.delivery.service.RestaurantService;


public class RestaurantFrame extends JFrame {

    private final RestaurantService restaurantService;
    private final DefaultListModel<String> restaurantListModel;
    private final JList<String> restaurantList;

    public RestaurantFrame() {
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
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));

        restaurantList.setFont(new Font("Arial", Font.PLAIN, 16));

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        panel.add(lblTitle, BorderLayout.NORTH);
        panel.add(new JScrollPane(restaurantList), BorderLayout.CENTER);

        add(panel, BorderLayout.CENTER);

        restaurantList.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    openMenu();
                }
            }
        });

        loadAvailableRestaurants();
    }

    private void loadAvailableRestaurants() {
        List<Restaurant> availableRestaurants =
                restaurantService.getAvailableRestaurants();

        restaurantListModel.clear();

        for (Restaurant restaurant : availableRestaurants) {
            restaurantListModel.addElement(restaurant.getName());
        }

        if (availableRestaurants.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "No restaurants are currently open."
            );
        }
    }

    private void openMenu() {
        String selectedRestaurant = restaurantList.getSelectedValue();

        if (selectedRestaurant == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a restaurant."
            );
            return;
        }

        MenuFrame menuFrame = new MenuFrame();
        menuFrame.setVisible(true);
    }
}
