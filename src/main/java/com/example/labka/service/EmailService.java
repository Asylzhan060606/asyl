package com.example.labka.service;

import com.example.labka.model.HotelBooking;
import com.example.labka.exception.BadRequestException;
import com.example.labka.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;
    private final boolean mailEnabled;
    private final String fromAddress;
    private final String configuredUsername;
    private final String configuredPassword;
    private final boolean failFast;

    public EmailService(JavaMailSender mailSender,
                        @Value("${app.mail.enabled:false}") boolean mailEnabled,
                        @Value("${app.mail.from:}") String fromAddress,
                        @Value("${spring.mail.username:}") String configuredUsername,
                        @Value("${spring.mail.password:}") String configuredPassword,
                        @Value("${app.mail.fail-fast:false}") boolean failFast) {
        this.mailSender = mailSender;
        this.mailEnabled = mailEnabled;
        this.fromAddress = fromAddress;
        this.configuredUsername = configuredUsername;
        this.configuredPassword = configuredPassword;
        this.failFast = failFast;
    }

    public void sendEmail(String to, String subject, String text) {
        sendEmail(to, subject, text, false);
    }

    public void sendRequiredEmail(String to, String subject, String text) {
        sendEmail(to, subject, text, true);
    }

    public boolean isDeliveryAvailable() {
        return mailEnabled && hasValidMailConfiguration();
    }

    public String getDeliveryStatus() {
        if (!mailEnabled) {
            return "disabled";
        }
        if (!hasValidMailConfiguration()) {
            return "misconfigured";
        }
        return "ready";
    }

    private void sendEmail(String to, String subject, String text, boolean failIfDisabled) {
        if (!mailEnabled || !hasValidMailConfiguration()) {
            if (failIfDisabled) {
                throw new BadRequestException(buildConfigurationErrorMessage());
            }
            log.info("Mail delivery is unavailable (status={}). Skip sending email to {} with subject '{}'",
                    getDeliveryStatus(), to, subject);
            return;
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        if (fromAddress != null && !fromAddress.isBlank()) {
            message.setFrom(fromAddress);
        }
        message.setSubject(subject);
        message.setText(text);
        try {
            mailSender.send(message);
            log.info("Email sent to {}", to);
        } catch (MailException ex) {
            if (failIfDisabled || failFast) {
                throw ex;
            }
            log.warn("Email send failed for {} with subject '{}': {}", to, subject, ex.getMessage());
        }
    }

    public void sendRegistrationEmail(User user) {
        if (user == null || user.getEmail() == null || user.getEmail().isBlank()) {
            return;
        }

        String fullName = normalizeName(user.getFullName());
        String text = "Hello, " + fullName + "!\n"
                + "Your registration in Qonaq booking system was completed successfully.\n"
                + "You can now sign in and use the system.";
        sendEmail(user.getEmail(), "Qonaq booking system registration", text);
    }

    public void sendVerificationCode(User user) {
        if (user == null || user.getEmail() == null || user.getEmail().isBlank()) {
            return;
        }

        String fullName = normalizeName(user.getFullName());
        String code = user.getVerificationCode() == null ? "" : user.getVerificationCode();
        String text = "Hello, " + fullName + "!\n"
                + "Your Qonaq booking system verification code is: " + code + "\n"
                + "It is valid for 10 minutes.";
        sendEmail(user.getEmail(), "Qonaq booking system verification code", text);
    }

    public void sendVerificationCode(String email, String fullName, String code) {
        if (email == null || email.isBlank()) {
            return;
        }

        String safeName = normalizeName(fullName);
        String text = "Hello, " + safeName + "!\n"
                + "Your Qonaq booking system verification code is: " + code + "\n"
                + "It is valid for 10 minutes.";
        sendRequiredEmail(email, "Qonaq booking system verification code", text);
    }

    public void sendPasswordChangedEmail(User user) {
        if (user == null || user.getEmail() == null || user.getEmail().isBlank()) {
            return;
        }

        String fullName = normalizeName(user.getFullName());
        String text = "Hello, " + fullName + "!\n"
                + "Your account password was changed successfully.\n"
                + "If you did not perform this action, contact the administrator.";
        sendEmail(user.getEmail(), "Qonaq booking system password changed", text);
    }

    public void sendPasswordChangeCode(User user) {
        if (user == null || user.getEmail() == null || user.getEmail().isBlank()) {
            return;
        }

        String fullName = normalizeName(user.getFullName());
        String code = user.getPasswordChangeCode() == null ? "" : user.getPasswordChangeCode();
        String text = "Hello, " + fullName + "!\n"
                + "Your Qonaq booking system password change code is: " + code + "\n"
                + "It is valid for 10 minutes.\n"
                + "Enter this code on your profile page to confirm the new password.";
        sendRequiredEmail(user.getEmail(), "Qonaq booking system password change code", text);
    }

    public void sendHotelBookingConfirmationEmail(HotelBooking booking) {
        if (booking == null || booking.getGuestEmail() == null || booking.getGuestEmail().isBlank()) {
            return;
        }

        String fullName = normalizeName(booking.getGuestFullName());
        String hotelName = booking.getHotel() == null || booking.getHotel().getName() == null
                ? "the selected hotel"
                : booking.getHotel().getName().trim();
        String roomType = booking.getRoomType() == null ? "room" : booking.getRoomType().name();
        String text = "Hello, " + fullName + "!\n"
                + "You booked " + hotelName + " from " + booking.getCheckIn() + " to " + booking.getCheckOut() + ".\n"
                + "Room type: " + roomType + ".\n"
                + "Rooms: " + booking.getRooms() + ".\n"
                + "Total: " + booking.getTotal() + ".\n"
                + "Thank you for choosing Qonaq booking system.";
        sendEmail(booking.getGuestEmail(), "Qonaq booking system booking confirmation", text);
    }

    private boolean hasValidMailConfiguration() {
        String username = configuredUsername == null ? "" : configuredUsername.trim();
        String password = configuredPassword == null ? "" : configuredPassword.trim();
        String from = fromAddress == null ? "" : fromAddress.trim();

        boolean placeholderUsername = username.isBlank()
                || "your_email@gmail.com".equalsIgnoreCase(username);
        boolean placeholderPassword = password.isBlank()
                || "your_password".equalsIgnoreCase(password);
        boolean placeholderFrom = from.isBlank()
                || "your_email@gmail.com".equalsIgnoreCase(from);
        return !placeholderUsername && !placeholderPassword && !placeholderFrom;
    }

    private String buildConfigurationErrorMessage() {
        return "Email sending is unavailable. Set APP_MAIL_ENABLED=true and configure MAIL_USERNAME, MAIL_PASSWORD, MAIL_FROM.";
    }

    private String normalizeName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            return "User";
        }
        return fullName.trim();
    }
}
