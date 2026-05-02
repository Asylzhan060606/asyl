package com.example.labka.config;

import com.example.labka.model.User;
import com.example.labka.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminUserInitializer {
    @Bean
    public CommandLineRunner adminSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            String email = "admin@labka.local";
            if (userRepository.findByEmailIgnoreCase(email).isPresent()) {
                return;
            }
            User admin = new User();
            admin.setUsername(email);
            admin.setEmail(email);
            admin.setFullName("System Admin");
            admin.setRole("ADMIN");
            admin.setPassword(passwordEncoder.encode("Admin123!"));
            userRepository.save(admin);
        };
    }
}
