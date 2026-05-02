package com.example.labka.factory;

import com.example.labka.model.User;
import com.example.labka.model.UserBuilder;
import org.springframework.stereotype.Component;

@Component
public class UserFactory {

    public User createPendingRegistration(String username,
                                          String email,
                                          String phone,
                                          String fullName,
                                          String encodedPassword) {
        return new UserBuilder()
                .username(username)
                .email(email)
                .phone(phone)
                .fullName(fullName)
                .password(encodedPassword)
                .role("USER")
                .enabled(false)
                .build();
    }

    public User createActiveUser(String username,
                                 String email,
                                 String phone,
                                 String fullName,
                                 String encodedPassword,
                                 String role) {
        return new UserBuilder()
                .username(username)
                .email(email)
                .phone(phone)
                .fullName(fullName)
                .password(encodedPassword)
                .role(role)
                .enabled(true)
                .verificationCode(null)
                .verificationExpiresAt(null)
                .build();
    }
}
