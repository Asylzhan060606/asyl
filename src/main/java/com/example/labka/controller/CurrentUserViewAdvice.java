package com.example.labka.controller;

import com.example.labka.model.User;
import com.example.labka.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class CurrentUserViewAdvice {
    private final UserRepository userRepository;

    public CurrentUserViewAdvice(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @ModelAttribute("currentUser")
    public User currentUser(Authentication authentication) {
        if (authentication == null || authentication.getName() == null || authentication.getName().isBlank()) {
            return null;
        }
        return userRepository.findByUsername(authentication.getName().trim()).orElse(null);
    }

    @ModelAttribute("currentUserInitials")
    public String currentUserInitials(Authentication authentication) {
        User user = currentUser(authentication);
        if (user == null) {
            return "Q";
        }
        String source = user.getFullName() != null && !user.getFullName().isBlank()
                ? user.getFullName().trim()
                : user.getUsername();
        if (source == null || source.isBlank()) {
            return "Q";
        }
        String[] parts = source.split("\\s+");
        StringBuilder initials = new StringBuilder();
        for (String part : parts) {
            if (!part.isBlank()) {
                initials.append(Character.toUpperCase(part.charAt(0)));
            }
            if (initials.length() == 2) {
                break;
            }
        }
        if (initials.isEmpty()) {
            initials.append(Character.toUpperCase(source.charAt(0)));
        }
        return initials.toString();
    }
}
