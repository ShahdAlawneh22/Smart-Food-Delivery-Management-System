
package com.delivery.service;

import com.delivery.persistence.DriverRepository;
import com.delivery.persistence.OrderRepository;

/**
 * Provides the driver assignment test launcher component of the Smart Food Delivery Management System.
 */
public class DriverAssignmentTestLauncher {

    /**
     * Creates a DriverAssignmentTestLauncher instance.
     */
    public DriverAssignmentTestLauncher() {
    }


    /**
     * Starts this application or a standalone test launcher.
     *
     * @param args the args value
     */
    public static void main(String[] args) {

        int orderId = 617;

        OrderEventPublisher publisher =
                NotificationConfiguration.createEmailPublisher();

        DriverAssignmentService assignmentService =
                new DriverAssignmentService(
                        new DriverRepository(),
                        new OrderRepository(),
                        publisher
                );

        DriverSelectionStrategy strategy =
                new NearestDriverStrategy();

        try {

            int driverId = assignmentService.assignDriver(
                    orderId,
                    strategy
            );

            System.out.println(
                    "Driver assigned successfully!"
            );

            System.out.println(
                    "Order ID: " + orderId
            );

            System.out.println(
                    "Assigned Driver ID: " + driverId
            );

        } catch (Exception e) {

            System.err.println(
                    "Driver assignment failed: "
                    + e.getMessage()
            );

            e.printStackTrace();
        }
    }
}
