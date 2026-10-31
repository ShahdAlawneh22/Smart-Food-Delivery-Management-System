
package com.delivery;

import javax.swing.SwingUtilities;
import com.delivery.presentation.RestaurantFrame;

/**
 * Provides the restaurant test launcher component of the Smart Food Delivery Management System.
 */
public class RestaurantTestLauncher {

    /**
     * Creates a RestaurantTestLauncher instance.
     */
    public RestaurantTestLauncher() {
    }


    /**
     * Starts this application or a standalone test launcher.
     *
     * @param args the args value
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            RestaurantFrame restaurantFrame = new RestaurantFrame();
            restaurantFrame.setVisible(true);
        });
    }
}
