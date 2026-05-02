package com.example.labka.service;

import com.example.labka.exception.BadRequestException;
import com.example.labka.model.User;
import com.example.labka.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.mail.MailSendException;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmailVerificationServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private EmailService emailService;

    private EmailVerificationService emailVerificationService;

    @BeforeEach
    void setUp() {
        emailVerificationService = new EmailVerificationService(userRepository, emailService);
    }

    @Test
    void startVerificationAutoActivatesWhenMailDeliveryUnavailable() {
        User user = new User();
        user.setEmail("user@example.com");
        user.setFullName("User");
        user.setRole("USER");

        when(emailService.isDeliveryAvailable()).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User saved = emailVerificationService.startVerification(user, "User");

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        verify(emailService, never()).sendVerificationCode(any(String.class), any(String.class), any(String.class));

        assertTrue(Boolean.TRUE.equals(saved.getEnabled()));
        assertNull(saved.getVerificationCode());
        assertNull(saved.getVerificationExpiresAt());
        assertEquals("user@example.com", captor.getValue().getEmail());
    }

    @Test
    void startVerificationCreatesCodeWhenMailDeliveryAvailable() {
        User user = new User();
        user.setEmail("user@example.com");
        user.setFullName("User");

        when(emailService.isDeliveryAvailable()).thenReturn(true);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User saved = emailVerificationService.startVerification(user, "User");

        assertEquals(Boolean.FALSE, saved.getEnabled());
        assertNotNull(saved.getVerificationCode());
        assertNotNull(saved.getVerificationExpiresAt());
        verify(emailService).sendVerificationCode("user@example.com", "User", saved.getVerificationCode());
    }

    @Test
    void resendFailsFastWhenMailDeliveryUnavailable() {
        User user = new User();
        user.setEmail("user@example.com");
        user.setEnabled(false);

        when(userRepository.findByEmailIgnoreCase("user@example.com")).thenReturn(Optional.of(user));
        when(emailService.isDeliveryAvailable()).thenReturn(false);

        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> emailVerificationService.resend("user@example.com")
        );

        assertEquals("Email sending is disabled in this environment", exception.getMessage());
        verify(emailService, never()).sendVerificationCode(any(User.class));
    }

    @Test
    void startVerificationAutoActivatesWhenMailSendFails() {
        User user = new User();
        user.setEmail("user@example.com");
        user.setFullName("User");
        user.setRole("USER");

        when(emailService.isDeliveryAvailable()).thenReturn(true);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        org.mockito.Mockito.doThrow(new MailSendException("SMTP failed"))
                .when(emailService)
                .sendVerificationCode(any(String.class), any(String.class), any(String.class));

        User saved = emailVerificationService.startVerification(user, "User");

        assertTrue(Boolean.TRUE.equals(saved.getEnabled()));
        assertNull(saved.getVerificationCode());
        assertNull(saved.getVerificationExpiresAt());
    }
}
