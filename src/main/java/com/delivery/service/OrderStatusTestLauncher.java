
package com.delivery.service;

import com.delivery.domain.OrderStatus;
import com.delivery.persistence.OrderRepository;
/**
 * Provides the order status test launcher component of the Smart Food Delivery Management System.
 */
public class OrderStatusTestLauncher {

    /**
     * Creates a OrderStatusTestLauncher instance.
     */
    public OrderStatusTestLauncher() {
    }


    /**
     * Starts this application or a standalone test launcher.
     *
     * @param args the args value
     */
    public static void main(String[] args) {

        // Use a real existing PENDING order for testing
    	int orderId = 617;
    	int customerId = 1;
        OrderEventPublisher publisher =
                NotificationConfiguration.createEmailPublisher();

        OrderStatusService statusService =
                new OrderStatusService(
                        new OrderRepository(),
                        new ConsoleNotificationService(),
                        publisher
                );

        try {

            boolean updated =
            		statusService.updateOrderStatus(
            		        orderId,
            		        customerId,
            		        OrderStatus.DELIVERED
            		);

            if (updated) {
                System.out.println(
                        "Order status updated successfully!"
                );
            } else {
                System.out.println(
                        "Order status update was rejected."
                );
            }

        } catch (Exception e) {
            System.err.println(
                    "Status update failed: " + e.getMessage()
            );

            e.printStackTrace();
        }
    }
}
