
package com.delivery;

import javax.swing.SwingUtilities;
import com.delivery.presentation.MenuFrame;

/**
 * Provides the menu test launcher component of the Smart Food Delivery Management System.
 */
public class MenuTestLauncher {

    /**
     * Creates a MenuTestLauncher instance.
     */
    public MenuTestLauncher() {
    }


    /**
     * Starts this application or a standalone test launcher.
     *
     * @param args the args value
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MenuFrame menuFrame = new MenuFrame(1);
            menuFrame.setVisible(true);
        });
    }
}
