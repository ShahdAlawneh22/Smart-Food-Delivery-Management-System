
package com.delivery;

import com.delivery.service.EmailSender;
import com.delivery.service.SmtpEmailSender;

/**
 * Provides the email test launcher component of the Smart Food Delivery Management System.
 */
public class EmailTestLauncher {

    /**
     * Creates a EmailTestLauncher instance.
     */
    public EmailTestLauncher() {
    }


    /**
     * Starts this application or a standalone test launcher.
     *
     * @param args the args value
     */
    public static void main(String[] args) {

        // Replace with the university email stored in PostgreSQL
    	String recipient = "s12240044@stu.najah.edu";

        EmailSender emailSender = new SmtpEmailSender();

        try {
            emailSender.sendEmail(
                    recipient,
                    "Smart Food Delivery - Test Email",
                    "Hello!\n\n"
                    + "This is a test email from "
                    + "Smart Food Delivery Management System.\n\n"
                    + "SMTP email sending is working successfully!"
            );

            System.out.println("Email sent successfully!");

        } catch (Exception e) {
            System.err.println(
                    "Email sending failed: " + e.getMessage()
            );
        }
    }
}
