package com.delivery.service;

/**
 * Defines the contract for email sender operations.
 */
public interface EmailSender {

    /**
     * Performs the send email operation.
     *
     * @param to the to value
     * @param subject the subject value
     * @param body the body value
     */
    void sendEmail(String to, String subject, String body);

}