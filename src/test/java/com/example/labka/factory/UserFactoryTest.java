package com.example.labka.factory;

import com.example.labka.model.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserFactoryTest {

    private final UserFactory userFactory = new UserFactory();

    @Test
    void createPendingRegistrationBuildsInactiveUser() {
        User user = userFactory.createPendingRegistration(
                "user@example.com",
                "user@example.com",
                "77001234567",
                "Test User",
                "encoded"
        );

        assertEquals("user@example.com", user.getUsername());
        assertEquals("user@example.com", user.getEmail());
        assertEquals("77001234567", user.getPhone());
        assertEquals("Test User", user.getFullName());
        assertEquals("encoded", user.getPassword());
        assertEquals("USER", user.getRole());
        assertFalse(Boolean.TRUE.equals(user.getEnabled()));
    }

    @Test
    void createActiveUserBuildsVerifiedUser() {
        User user = userFactory.createActiveUser(
                "admin@example.com",
                "admin@example.com",
                null,
                "Admin User",
                "encoded",
                "ADMIN"
        );

        assertEquals("ADMIN", user.getRole());
        assertTrue(Boolean.TRUE.equals(user.getEnabled()));
        assertNull(user.getVerificationCode());
        assertNull(user.getVerificationExpiresAt());
    }
}
