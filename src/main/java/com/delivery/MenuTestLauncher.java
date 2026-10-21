
package com.delivery;

import javax.swing.SwingUtilities;
import com.delivery.presentation.MenuFrame;

public class MenuTestLauncher {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MenuFrame menuFrame = new MenuFrame(1);
            menuFrame.setVisible(true);
        });
    }
}
