package com.example.labka.service;

import com.example.labka.api.dto.RegisterRequest;
import com.example.labka.dto.ProfileUpdateForm;
import com.example.labka.exception.BadRequestException;
import com.example.labka.exception.ConflictException;
import com.example.labka.factory.UserFactory;
import com.example.labka.model.User;
import com.example.labka.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;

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
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private EmailVerificationService emailVerificationService;

    @Mock
    private EmailService emailService;

    private UserFactory userFactory;
    private UserService userService;

    @BeforeEach
    void setUp() {
        userFactory = new UserFactory();
        userService = new UserService(userRepository, passwordEncoder, emailVerificationService, userFactory, emailService);
    }

    @Test
    void registerRejectsMissingEmailAndPhone() {
        RegisterRequest request = new RegisterRequest();
        request.setPassword("secret1");

        BadRequestException exception = assertThrows(BadRequestException.class, () -> userService.register(request));

        assertEquals("Email or phone is required", exception.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    void registerRejectsShortPassword() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("user@example.com");
        request.setPassword("12345");

        BadRequestException exception = assertThrows(BadRequestException.class, () -> userService.register(request));

        assertEquals("Password length must be at least 6", exception.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    void registerRejectsDuplicateEmail() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("user@example.com");
        request.setPassword("secret1");

        when(userRepository.existsByEmailIgnoreCase("user@example.com")).thenReturn(true);

        ConflictException exception = assertThrows(ConflictException.class, () -> userService.register(request));

        assertEquals("Email already exists", exception.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    void registerNormalizesPhoneAndSavesEnabledUserWhenEmailMissing() {
        RegisterRequest request = new RegisterRequest();
        request.setFullName("  Test User  ");
        request.setPhone("+7 (700) 123-45-67");
        request.setPassword("secret1");

        when(passwordEncoder.encode("secret1")).thenReturn("encoded-password");
        when(userRepository.existsByPhone("77001234567")).thenReturn(false);
        when(userRepository.existsByUsernameIgnoreCase("77001234567")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User created = userService.register(request);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();

        assertEquals("77001234567", saved.getUsername());
        assertEquals("77001234567", saved.getPhone());
        assertEquals("Test User", saved.getFullName());
        assertEquals("encoded-password", saved.getPassword());
        assertEquals("USER", saved.getRole());
        assertTrue(Boolean.TRUE.equals(saved.getEnabled()));
        assertNull(saved.getVerificationCode());
        assertNull(saved.getVerificationExpiresAt());

        assertEquals("77001234567", created.getUsername());
        verify(emailVerificationService, never()).startVerification(any(User.class), any());
    }

    @Test
    void registerDelegatesEmailRegistrationsToVerificationFlow() {
        RegisterRequest request = new RegisterRequest();
        request.setFullName("User");
        request.setEmail("USER@example.com");
        request.setPassword("secret1");

        when(passwordEncoder.encode("secret1")).thenReturn("encoded-password");
        when(userRepository.existsByEmailIgnoreCase("user@example.com")).thenReturn(false);
        when(userRepository.existsByUsernameIgnoreCase("user@example.com")).thenReturn(false);
        when(emailVerificationService.startVerification(any(User.class), any())).thenAnswer(invocation -> invocation.getArgument(0));

        User created = userService.register(request);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(emailVerificationService).startVerification(captor.capture(), org.mockito.ArgumentMatchers.eq("User"));
        User pendingVerification = captor.getValue();

        assertEquals("user@example.com", pendingVerification.getEmail());
        assertEquals("user@example.com", pendingVerification.getUsername());
        assertEquals("encoded-password", pendingVerification.getPassword());
        assertEquals("USER", pendingVerification.getRole());
        assertEquals("user@example.com", created.getUsername());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void createByAdminRejectsUnsupportedRole() {
        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> userService.createByAdmin("Admin", "admin@example.com", null, "secret1", "manager")
        );

        assertEquals("Role must be USER or ADMIN", exception.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    void updateProfileSavesFullNameAndAvatar() {
        User user = new User();
        user.setUsername("user@example.com");
        user.setFullName("Old Name");

        ProfileUpdateForm form = new ProfileUpdateForm();
        form.setFullName("  New Name  ");

        when(userRepository.findByUsername("user@example.com")).thenReturn(java.util.Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User updated = userService.updateProfile("user@example.com", form, "/uploads/avatars/avatar.png");

        assertEquals("New Name", updated.getFullName());
        assertEquals("/uploads/avatars/avatar.png", updated.getAvatarUrl());
    }

    @Test
    void updateProfileRejectsBlankFullName() {
        User user = new User();
        user.setUsername("user@example.com");

        ProfileUpdateForm form = new ProfileUpdateForm();
        form.setFullName("   ");

        when(userRepository.findByUsername("user@example.com")).thenReturn(java.util.Optional.of(user));

        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> userService.updateProfile("user@example.com", form, null)
        );

        assertEquals("Full name is required", exception.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    void requestPasswordChangeSavesPendingPasswordAndSendsCode() {
        User user = new User();
        user.setUsername("user@example.com");
        user.setEmail("user@example.com");
        user.setPassword("stored-password");

        when(userRepository.findByUsername("user@example.com")).thenReturn(java.util.Optional.of(user));
        when(emailService.isDeliveryAvailable()).thenReturn(true);
        when(passwordEncoder.matches("old-secret", "stored-password")).thenReturn(true);
        when(passwordEncoder.matches("secret1", "stored-password")).thenReturn(false);
        when(passwordEncoder.encode("secret1")).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        userService.requestPasswordChange("user@example.com", "old-secret", "secret1", "secret1");

        assertEquals("encoded-password", user.getPendingPassword());
        assertNotNull(user.getPasswordChangeCode());
        assertNotNull(user.getPasswordChangeExpiresAt());
        verify(emailService).sendPasswordChangeCode(user);
    }

    @Test
    void confirmPasswordChangeAppliesPendingPasswordAndClearsCode() {
        User user = new User();
        user.setUsername("user@example.com");
        user.setEmail("user@example.com");
        user.setPassword("old-password");
        user.setPendingPassword("encoded-password");
        user.setPasswordChangeCode("123456");
        user.setPasswordChangeExpiresAt(Instant.now().plusSeconds(300));

        when(userRepository.findByUsername("user@example.com")).thenReturn(java.util.Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User updated = userService.confirmPasswordChange("user@example.com", "123456");

        assertEquals("encoded-password", updated.getPassword());
        assertNull(updated.getPendingPassword());
        assertNull(updated.getPasswordChangeCode());
        assertNull(updated.getPasswordChangeExpiresAt());
        verify(emailService).sendPasswordChangedEmail(updated);
    }
}
