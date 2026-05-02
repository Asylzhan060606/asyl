package com.example.labka.controller;

import com.example.labka.dto.EmailSendRequest;
import com.example.labka.service.EmailService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/email")
public class EmailController {
    private final EmailService emailService;
    private final boolean mailEnabled;
    private final String mailHost;
    private final String mailUsername;
    private final String mailPassword;
    private final String mailFrom;

    public EmailController(EmailService emailService,
                           @Value("${app.mail.enabled:false}") boolean mailEnabled,
                           @Value("${spring.mail.host:}") String mailHost,
                           @Value("${spring.mail.username:}") String mailUsername,
                           @Value("${spring.mail.password:}") String mailPassword,
                           @Value("${app.mail.from:}") String mailFrom) {
        this.emailService = emailService;
        this.mailEnabled = mailEnabled;
        this.mailHost = mailHost;
        this.mailUsername = mailUsername;
        this.mailPassword = mailPassword;
        this.mailFrom = mailFrom;
    }

    @GetMapping("/status")
    public ResponseEntity<?> status() {
        return ResponseEntity.ok(Map.of(
                "mailEnabled", mailEnabled,
                "deliveryStatus", emailService.getDeliveryStatus(),
                "smtpHost", mailHost == null || mailHost.isBlank() ? "not-set" : mailHost,
                "usernameConfigured", isConfigured(mailUsername, "your_email@gmail.com"),
                "passwordConfigured", isConfigured(mailPassword, "your_password"),
                "fromConfigured", isConfigured(mailFrom, "your_email@gmail.com")
        ));
    }

    @PostMapping("/send")
    public ResponseEntity<?> send(@Valid @RequestBody EmailSendRequest request) {
        emailService.sendRequiredEmail(request.getTo(), request.getSubject(), request.getText());
        return ResponseEntity.ok(Map.of(
                "message", "Email sent",
                "to", request.getTo(),
                "subject", request.getSubject()
        ));
    }

    private boolean isConfigured(String value, String placeholder) {
        if (value == null || value.isBlank()) {
            return false;
        }
        return !placeholder.equalsIgnoreCase(value.trim());
    }
}
