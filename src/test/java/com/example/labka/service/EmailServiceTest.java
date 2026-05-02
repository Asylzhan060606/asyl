package com.example.labka.service;

import com.example.labka.exception.BadRequestException;
import org.junit.jupiter.api.Test;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;

class EmailServiceTest {

    @Test
    void requiredEmailFailsWhenPasswordIsNotConfigured() {
        JavaMailSender mailSender = mock(JavaMailSender.class);
        EmailService emailService = new EmailService(
                mailSender,
                true,
                "noreply@example.com",
                "user@example.com",
                "",
                false
        );

        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> emailService.sendRequiredEmail("user@example.com", "Subject", "Text")
        );

        assertEquals(
                "Email sending is unavailable. Set APP_MAIL_ENABLED=true and configure MAIL_USERNAME, MAIL_PASSWORD, MAIL_FROM.",
                exception.getMessage()
        );
    }

    @Test
    void optionalEmailDoesNotFailWhenMailServerRejectsMessage() {
        JavaMailSender mailSender = mock(JavaMailSender.class);
        doThrow(new MailSendException("SMTP error")).when(mailSender).send(org.mockito.ArgumentMatchers.any(org.springframework.mail.SimpleMailMessage.class));

        EmailService emailService = new EmailService(
                mailSender,
                true,
                "noreply@example.com",
                "user@example.com",
                "app-password",
                false
        );

        emailService.sendEmail("user@example.com", "Subject", "Text");
    }
}
