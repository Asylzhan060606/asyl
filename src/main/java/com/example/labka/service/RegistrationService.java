package com.example.labka.service;

import com.example.labka.dto.RegisterForm;
import com.example.labka.exception.ConflictException;
import com.example.labka.exception.FieldValidationException;
import com.example.labka.factory.UserFactory;
import com.example.labka.model.User;
import com.example.labka.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Objects;

@Service
public class RegistrationService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailVerificationService emailVerificationService;
    private final UserFactory userFactory;

    public RegistrationService(UserRepository userRepository,
                               PasswordEncoder passwordEncoder,
                               EmailVerificationService emailVerificationService,
                               UserFactory userFactory) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailVerificationService = emailVerificationService;
        this.userFactory = userFactory;
    }

    public User register(RegisterForm form) {
        String email = normalizeEmail(form.getEmail());
        String phone = normalizePhone(form.getPhone());
        form.setEmail(email);
        form.setPhone(phone);

        if (!Objects.equals(form.getPassword(), form.getConfirmPassword())) {
            throw new FieldValidationException("confirmPassword", "Passwords do not match");
        }
        if (email == null || email.isBlank()) {
            throw new FieldValidationException("email", "Email is required");
        }
        if (!isValidEmail(email)) {
            throw new FieldValidationException("email", "Email is invalid");
        }
        if (phone != null && !phone.isBlank() && !isValidPhone(phone)) {
            throw new FieldValidationException("phone", "Phone is invalid");
        }

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("Email already exists");
        }
        if (phone != null && !phone.isBlank() && userRepository.existsByPhone(phone)) {
            throw new ConflictException("Phone already exists");
        }

        String loginIdentifier = email;
        if (userRepository.existsByUsernameIgnoreCase(loginIdentifier)) {
            throw new ConflictException("User already exists");
        }

        User user = userFactory.createPendingRegistration(
                loginIdentifier,
                email,
                phone,
                form.getFullName() == null ? "" : form.getFullName().trim(),
                passwordEncoder.encode(form.getPassword())
        );
        return emailVerificationService.startVerification(user, form.getFullName());
    }

    private String normalizeEmail(String email) {
        if (email == null) {
            return null;
        }
        String trimmed = email.trim();
        return trimmed.isEmpty() ? null : trimmed.toLowerCase(Locale.ROOT);
    }

    private String normalizePhone(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        StringBuilder builder = new StringBuilder();
        for (char ch : trimmed.toCharArray()) {
            if (Character.isDigit(ch)) {
                builder.append(ch);
            }
        }
        return builder.length() == 0 ? null : builder.toString();
    }

    private boolean isValidEmail(String email) {
        return email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    }

    private boolean isValidPhone(String phone) {
        int digits = 0;
        for (char ch : phone.toCharArray()) {
            if (Character.isDigit(ch)) {
                digits++;
            }
        }
        return digits >= 7;
    }
}
