
package com.delivery;

import javax.swing.SwingUtilities;
import com.delivery.presentation.RestaurantFrame;

public class RestaurantTestLauncher {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            RestaurantFrame restaurantFrame = new RestaurantFrame();
            restaurantFrame.setVisible(true);
        });
    }
}
