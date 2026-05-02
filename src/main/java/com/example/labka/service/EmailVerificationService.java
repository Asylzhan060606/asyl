package com.example.labka.service;

import com.example.labka.exception.BadRequestException;
import com.example.labka.exception.NotFoundException;
import com.example.labka.model.User;
import com.example.labka.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

@Service
public class EmailVerificationService {
    private static final Logger log = LoggerFactory.getLogger(EmailVerificationService.class);

    private final UserRepository userRepository;
    private final EmailService emailService;
    private final SecureRandom secureRandom = new SecureRandom();

    public EmailVerificationService(UserRepository userRepository,
                                    EmailService emailService) {
        this.userRepository = userRepository;
        this.emailService = emailService;
    }

    public User startVerification(User user, String displayName) {
        if (user == null) {
            throw new IllegalArgumentException("User is required");
        }
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new BadRequestException("Email is required for verification");
        }

        if (!emailService.isDeliveryAvailable()) {
            user.setEnabled(true);
            user.setVerificationCode(null);
            user.setVerificationExpiresAt(null);
            User savedUser = userRepository.save(user);
            log.warn("Mail delivery is unavailable. Auto-activating account for {}", savedUser.getEmail());
            return savedUser;
        }

        user.setEnabled(false);
        user.setVerificationCode(generateVerificationCode());
        user.setVerificationExpiresAt(Instant.now().plus(10, ChronoUnit.MINUTES));
        User savedUser = userRepository.save(user);
        try {
            emailService.sendVerificationCode(savedUser.getEmail(), displayName, savedUser.getVerificationCode());
            return savedUser;
        } catch (MailException ex) {
            savedUser.setEnabled(true);
            savedUser.setVerificationCode(null);
            savedUser.setVerificationExpiresAt(null);
            User fallbackUser = userRepository.save(savedUser);
            log.warn("Verification email failed for {}. Auto-activating account. Cause: {}",
                    fallbackUser.getEmail(), ex.getMessage());
            return fallbackUser;
        }
    }

    public void resend(String email) {
        String normalizedEmail = normalizeEmail(email);
        if (normalizedEmail == null) {
            throw new BadRequestException("Email is required");
        }

        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new NotFoundException("User not found"));

        if (Boolean.TRUE.equals(user.getEnabled())) {
            throw new BadRequestException("Account is already verified");
        }

        if (!emailService.isDeliveryAvailable()) {
            throw new BadRequestException("Email sending is disabled in this environment");
        }

        user.setVerificationCode(generateVerificationCode());
        user.setVerificationExpiresAt(Instant.now().plus(10, ChronoUnit.MINUTES));
        userRepository.save(user);
        emailService.sendVerificationCode(user);
    }

    public User verify(String email, String code) {
        String normalizedEmail = normalizeEmail(email);
        String normalizedCode = code == null ? null : code.trim();
        if (normalizedEmail == null || normalizedCode == null || normalizedCode.isBlank()) {
            throw new BadRequestException("Email and code are required");
        }

        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new NotFoundException("User not found"));

        if (Boolean.TRUE.equals(user.getEnabled())) {
            return user;
        }

        if (user.getVerificationCode() == null || !user.getVerificationCode().equals(normalizedCode)) {
            throw new BadRequestException("Invalid verification code");
        }

        Instant expiresAt = user.getVerificationExpiresAt();
        if (expiresAt != null && Instant.now().isAfter(expiresAt)) {
            throw new BadRequestException("Verification code expired");
        }

        user.setEnabled(true);
        user.setVerificationCode(null);
        user.setVerificationExpiresAt(null);
        User savedUser = userRepository.save(user);
        emailService.sendRegistrationEmail(savedUser);
        return savedUser;
    }

    private String normalizeEmail(String email) {
        if (email == null) {
            return null;
        }
        String trimmed = email.trim();
        return trimmed.isEmpty() ? null : trimmed.toLowerCase(Locale.ROOT);
    }

    private String generateVerificationCode() {
        int code = secureRandom.nextInt(900000) + 100000;
        return Integer.toString(code);
    }
}
