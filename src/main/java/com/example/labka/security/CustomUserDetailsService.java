package com.example.labka.security;

import com.example.labka.model.User;
import com.example.labka.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        String normalizedInput = username == null ? "" : username.trim();
        final String email;
        final String phone;
        final String normalized;
        if (normalizedInput.contains("@")) {
            email = normalizedInput.toLowerCase();
            phone = null;
            normalized = email;
        } else {
            String normalizedPhone = normalizePhone(normalizedInput);
            email = null;
            phone = normalizedPhone;
            normalized = normalizedPhone == null ? normalizedInput : normalizedPhone;
        }

        User user;
        if (email != null) {
            user = userRepository.findByUsernameIgnoreCaseOrEmailIgnoreCase(normalized, email)
                    .orElse(null);
        } else {
            user = userRepository.findByUsernameIgnoreCaseOrPhone(normalized, phone)
                    .orElse(null);
            if (user == null && phone != null && !phone.isBlank()) {
                String phoneWithPlus = "+" + phone;
                user = userRepository.findByUsernameIgnoreCaseOrPhone(phoneWithPlus, phoneWithPlus)
                        .orElse(null);
            }
        }

        if (user == null) {
            throw new UsernameNotFoundException("User not found: " + normalized);
        }

        boolean disabled = user.getEnabled() != null && !user.getEnabled();

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPassword())
                .disabled(disabled)
                .roles(user.getRole())
                .build();
    }

    private String normalizePhone(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String trimmed = raw.trim();
        StringBuilder builder = new StringBuilder();
        for (char ch : trimmed.toCharArray()) {
            if (Character.isDigit(ch)) {
                builder.append(ch);
            }
        }
        return builder.length() == 0 ? null : builder.toString();
    }
}
