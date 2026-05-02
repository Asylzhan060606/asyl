package com.example.labka.model;

import java.time.Instant;

public class UserBuilder {
    private final User user;

    public UserBuilder() {
        this.user = new User();
    }

    public UserBuilder username(String username) {
        user.setUsername(username);
        return this;
    }

    public UserBuilder fullName(String fullName) {
        user.setFullName(fullName);
        return this;
    }

    public UserBuilder email(String email) {
        user.setEmail(email);
        return this;
    }

    public UserBuilder phone(String phone) {
        user.setPhone(phone);
        return this;
    }

    public UserBuilder password(String password) {
        user.setPassword(password);
        return this;
    }

    public UserBuilder role(String role) {
        user.setRole(role);
        return this;
    }

    public UserBuilder enabled(Boolean enabled) {
        user.setEnabled(enabled);
        return this;
    }

    public UserBuilder verificationCode(String verificationCode) {
        user.setVerificationCode(verificationCode);
        return this;
    }

    public UserBuilder verificationExpiresAt(Instant verificationExpiresAt) {
        user.setVerificationExpiresAt(verificationExpiresAt);
        return this;
    }

    public User build() {
        return user;
    }
}
