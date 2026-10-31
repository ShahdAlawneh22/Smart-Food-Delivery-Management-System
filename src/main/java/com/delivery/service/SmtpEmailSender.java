
package com.delivery.service;

import java.util.Properties;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

/**
 * Provides the smtp email sender component of the Smart Food Delivery Management System.
 */
public class SmtpEmailSender implements EmailSender {

    /**
     * Creates a SmtpEmailSender instance.
     */
    public SmtpEmailSender() {
    }
    /**
     * Performs the send email operation.
     *
     * @param to the to value
     * @param subject the subject value
     * @param body the body value
     */


    @Override
    public void sendEmail(String to, String subject, String body) {

        if (to == null || to.isBlank()
                || subject == null || subject.isBlank()
                || body == null || body.isBlank()) {
            throw new IllegalArgumentException(
                    "Email recipient, subject and body are required");
        }

        String host = System.getenv("SMTP_HOST");
        String port = System.getenv("SMTP_PORT");
        String username = System.getenv("SMTP_USERNAME");
        String password = System.getenv("SMTP_PASSWORD");

        if (host == null || host.isBlank()
                || port == null || port.isBlank()
                || username == null || username.isBlank()
                || password == null || password.isBlank()) {

            throw new IllegalStateException(
                    "SMTP environment variables are missing");
        }

        Properties properties = new Properties();
        properties.put("mail.smtp.auth", "true");
        properties.put("mail.smtp.starttls.enable", "true");
        properties.put("mail.smtp.starttls.required", "true");
        properties.put("mail.smtp.host", host);
        properties.put("mail.smtp.port", port);
        properties.put("mail.smtp.connectiontimeout", "10000");
        properties.put("mail.smtp.timeout", "10000");
        properties.put("mail.smtp.writetimeout", "10000");

        Session session = Session.getInstance(
                properties,
                new Authenticator() {
                    /**
                     * Returns the password authentication.
                     *
                     * @return the result of this operation
                     */
                    @Override
                    protected PasswordAuthentication
                            getPasswordAuthentication() {

                        return new PasswordAuthentication(
                                username, password);
                    }
                });

        try {
            MimeMessage message = new MimeMessage(session);

            message.setFrom(new InternetAddress(username));
            message.setRecipients(
                    Message.RecipientType.TO,
                    InternetAddress.parse(to, true));

            message.setSubject(subject, "UTF-8");
            message.setText(body, "UTF-8");

            Transport.send(message);

        } catch (MessagingException e) {
            throw new IllegalStateException(
                    "Failed to send email notification", e);
        }
    }
}
