package com.example.labka.service;

import com.example.labka.api.dto.RegisterRequest;
import com.example.labka.dto.ProfileUpdateForm;
import com.example.labka.exception.BadRequestException;
import com.example.labka.exception.ConflictException;
import com.example.labka.exception.NotFoundException;
import com.example.labka.factory.UserFactory;
import com.example.labka.model.User;
import com.example.labka.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailVerificationService emailVerificationService;
    private final UserFactory userFactory;
    private final EmailService emailService;
    private final SecureRandom secureRandom = new SecureRandom();

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       EmailVerificationService emailVerificationService,
                       UserFactory userFactory,
                       EmailService emailService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailVerificationService = emailVerificationService;
        this.userFactory = userFactory;
        this.emailService = emailService;
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found: " + id));
    }

    /**
     * MVP registration: minimal required rules:
     * - Email or phone must be present
     * - Email/phone format must be valid
     * - password length >= 6 (bean validation + defensive check)
     * - email/phone (and derived username) must be unique
     */
    public User register(RegisterRequest request) {
        String email = normalizeEmail(request.getEmail());
        String phone = normalizePhone(request.getPhone());

        if ((email == null || email.isBlank()) && (phone == null || phone.isBlank())) {
            throw new BadRequestException("Email or phone is required");
        }
        if (email != null && !email.isBlank() && !isValidEmail(email)) {
            throw new BadRequestException("Email is invalid");
        }
        if (phone != null && !phone.isBlank() && !isValidPhone(phone)) {
            throw new BadRequestException("Phone is invalid");
        }
        String password = request.getPassword();
        if (password == null || password.isBlank() || password.length() < 6) {
            throw new BadRequestException("Password length must be at least 6");
        }

        if (email != null && !email.isBlank() && userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("Email already exists");
        }
        if (phone != null && !phone.isBlank() && userRepository.existsByPhone(phone)) {
            throw new ConflictException("Phone already exists");
        }

        String username = email != null && !email.isBlank() ? email : phone;
        if (username != null && userRepository.existsByUsernameIgnoreCase(username)) {
            throw new ConflictException("Username already exists");
        }

        User user = userFactory.createPendingRegistration(
                username,
                email,
                phone,
                normalizeFullName(request.getFullName()),
                passwordEncoder.encode(password)
        );
        if (email != null && !email.isBlank()) {
            return emailVerificationService.startVerification(user, request.getFullName());
        }

        return userRepository.save(userFactory.createActiveUser(
                user.getUsername(),
                user.getEmail(),
                user.getPhone(),
                user.getFullName(),
                user.getPassword(),
                user.getRole()
        ));
    }

    public User createByAdmin(String fullName, String email, String phone, String password, String role) {
        String normalizedEmail = normalizeEmail(email);
        String normalizedPhone = normalizePhone(phone);

        if ((normalizedEmail == null || normalizedEmail.isBlank()) && (normalizedPhone == null || normalizedPhone.isBlank())) {
            throw new BadRequestException("Email or phone is required");
        }
        if (normalizedEmail != null && !normalizedEmail.isBlank() && !isValidEmail(normalizedEmail)) {
            throw new BadRequestException("Email is invalid");
        }
        if (normalizedPhone != null && !normalizedPhone.isBlank() && !isValidPhone(normalizedPhone)) {
            throw new BadRequestException("Phone is invalid");
        }
        if (password == null || password.isBlank() || password.length() < 6) {
            throw new BadRequestException("Password length must be at least 6");
        }

        if (normalizedEmail != null && !normalizedEmail.isBlank() && userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("Email already exists");
        }
        if (normalizedPhone != null && !normalizedPhone.isBlank() && userRepository.existsByPhone(normalizedPhone)) {
            throw new ConflictException("Phone already exists");
        }

        String username = normalizedEmail != null && !normalizedEmail.isBlank() ? normalizedEmail : normalizedPhone;
        if (username != null && userRepository.existsByUsernameIgnoreCase(username)) {
            throw new ConflictException("Username already exists");
        }

        String normalizedRole = role == null || role.isBlank()
                ? "USER"
                : role.trim().toUpperCase(Locale.ROOT);
        if (!normalizedRole.equals("USER") && !normalizedRole.equals("ADMIN")) {
            throw new BadRequestException("Role must be USER or ADMIN");
        }
        User user = userFactory.createActiveUser(
                username,
                normalizedEmail,
                normalizedPhone,
                normalizeFullName(fullName),
                passwordEncoder.encode(password),
                normalizedRole
        );
        return userRepository.save(user);
    }

    public Optional<User> findByUsername(String username) {
        if (username == null || username.isBlank()) {
            return Optional.empty();
        }
        return userRepository.findByUsername(username.trim());
    }

    public User updateProfile(String username, ProfileUpdateForm form, String avatarUrl) {
        if (username == null || username.isBlank()) {
            throw new NotFoundException("User not found");
        }
        User user = userRepository.findByUsername(username.trim())
                .orElseThrow(() -> new NotFoundException("User not found"));

        String fullName = normalizeFullName(form.getFullName());
        if (fullName.isBlank()) {
            throw new BadRequestException("Full name is required");
        }

        user.setFullName(fullName);
        user.setAvatarUrl(avatarUrl);
        return userRepository.save(user);
    }

    public void requestPasswordChange(String username, String oldPassword, String newPassword, String confirmPassword) {
        User user = findExistingUser(username);
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new BadRequestException("Email is required for password change");
        }
        if (oldPassword == null || oldPassword.isBlank()) {
            throw new BadRequestException("Current password is required");
        }
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BadRequestException("Current password is incorrect");
        }
        if (newPassword == null || newPassword.isBlank() || newPassword.length() < 6) {
            throw new BadRequestException("Password length must be at least 6");
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new BadRequestException("Passwords do not match");
        }
        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            throw new BadRequestException("New password must be different from current password");
        }
        if (!emailService.isDeliveryAvailable()) {
            throw new BadRequestException("Email sending is disabled in this environment");
        }

        user.setPendingPassword(passwordEncoder.encode(newPassword));
        user.setPasswordChangeCode(generateSixDigitCode());
        user.setPasswordChangeExpiresAt(Instant.now().plus(10, ChronoUnit.MINUTES));
        User savedUser = userRepository.save(user);
        emailService.sendPasswordChangeCode(savedUser);
    }

    public User confirmPasswordChange(String username, String code) {
        User user = findExistingUser(username);
        String normalizedCode = code == null ? null : code.trim();
        if (normalizedCode == null || normalizedCode.isBlank()) {
            throw new BadRequestException("Code is required");
        }
        if (user.getPasswordChangeCode() == null || user.getPendingPassword() == null) {
            throw new BadRequestException("Request a password change code first");
        }
        if (!user.getPasswordChangeCode().equals(normalizedCode)) {
            throw new BadRequestException("Invalid password change code");
        }
        Instant expiresAt = user.getPasswordChangeExpiresAt();
        if (expiresAt != null && Instant.now().isAfter(expiresAt)) {
            throw new BadRequestException("Password change code expired");
        }

        user.setPassword(user.getPendingPassword());
        user.setPendingPassword(null);
        user.setPasswordChangeCode(null);
        user.setPasswordChangeExpiresAt(null);
        User savedUser = userRepository.save(user);
        emailService.sendPasswordChangedEmail(savedUser);
        return savedUser;
    }

    private User findExistingUser(String username) {
        if (username == null || username.isBlank()) {
            throw new NotFoundException("User not found");
        }
        return userRepository.findByUsername(username.trim())
                .orElseThrow(() -> new NotFoundException("User not found"));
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

    private String normalizeFullName(String fullName) {
        if (fullName == null) {
            return "";
        }
        String trimmed = fullName.trim();
        return trimmed.length() > 120 ? trimmed.substring(0, 120) : trimmed;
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

    private String generateSixDigitCode() {
        int code = secureRandom.nextInt(900000) + 100000;
        return Integer.toString(code);
    }
}
