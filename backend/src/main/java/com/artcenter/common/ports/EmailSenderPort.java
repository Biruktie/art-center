package com.artcenter.common.ports;

/**
 * Abstraction over external email delivery (ART-107: Mailpit locally, Brevo SMTP in demo).
 */
public interface EmailSenderPort {

    void send(String to, String subject, String body);
}
