
package com.delivery.presentation;

import java.awt.BorderLayout;
import java.awt.Font;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JFrame;
import javax.swing.JList;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

import com.delivery.domain.MenuItem;
import com.delivery.service.MenuService;

public class MenuFrame extends JFrame {

    private final MenuService menuService;
    private final DefaultListModel<String> menuListModel;
    private final int restaurantId;

    public MenuFrame(int restaurantId) {
        this.restaurantId = restaurantId;
        menuService = new MenuService();
        menuListModel = new DefaultListModel<>();

        setTitle("Restaurant Menu");
        setSize(450, 350);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JLabel lblTitle = new JLabel(
                "Available Menu Items",
                SwingConstants.CENTER
        );
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));

        JList<String> menuList = new JList<>(menuListModel);
        menuList.setFont(new Font("Arial", Font.PLAIN, 16));

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(lblTitle, BorderLayout.NORTH);
        panel.add(new JScrollPane(menuList), BorderLayout.CENTER);

        add(panel, BorderLayout.CENTER);

        loadAvailableMenuItems();
    }

    private void loadAvailableMenuItems() {
        List<MenuItem> availableItems =
                menuService.getAvailableMenuItems(restaurantId);

        menuListModel.clear();

        for (MenuItem item : availableItems) {
            String menuText = item.getName()
                    + " - "
                    + String.format("%.2f", item.getPrice());

            menuListModel.addElement(menuText);
        }
    }
}
