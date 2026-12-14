
package com.delivery;

import javax.swing.SwingUtilities;

import com.delivery.persistence.DriverRepository;
import com.delivery.persistence.OrderRepository;
import com.delivery.presentation.LoginFrame;

import com.delivery.service.ConsoleNotificationService;
import com.delivery.service.DriverAssignmentService;
import com.delivery.service.NotificationConfiguration;
import com.delivery.service.OrderEventPublisher;
import com.delivery.service.OrderStatusService;
import com.delivery.persistence.RestaurantRepository;
import com.delivery.service.OrderService;

/**
 * Provides the main component of the Smart Food Delivery Management System.
 */
public class Main {

	/**
	 * Prevents creating instances of the Main class.
	 */
	private Main() {
	    // Utility class: no instances required.
	}


    /**
     * Starts this application or a standalone test launcher.
     *
     * @param args the args value
     */
    public static void main(String[] args) {

        // Create one publisher with the Email Observer registered
        OrderEventPublisher publisher =
                NotificationConfiguration.createEmailPublisher();

        // Share the publisher between Sprint 3 services
        OrderRepository orderRepository = new OrderRepository();
        OrderService orderService = new OrderService(
                orderRepository,
                new RestaurantRepository(),
                publisher
        );
        OrderStatusService orderStatusService =
                new OrderStatusService(
                        orderRepository,
                        new ConsoleNotificationService(),
                        publisher
                );

        DriverAssignmentService driverAssignmentService =
                new DriverAssignmentService(
                        new DriverRepository(),
                        orderRepository,
                        publisher
                );

        // Start GUI with the shared Sprint 3 services
        SwingUtilities.invokeLater(() -> {

        	LoginFrame loginFrame = new LoginFrame(
        	        orderService,
        	        orderStatusService,
        	        driverAssignmentService
        	);

            loginFrame.setVisible(true);
        });
    }
}
