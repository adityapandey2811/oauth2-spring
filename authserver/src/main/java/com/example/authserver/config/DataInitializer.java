package com.example.authserver.config;

import com.example.authserver.entity.User;
import com.example.authserver.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Create admin user
        User admin = User.builder()
                .username("admin")
                .password(passwordEncoder.encode("admin123"))
                .enabled(true)
                .roles(Set.of("ROLE_ADMIN", "ROLE_USER"))
                .build();

        // Create regular user
        User user = User.builder()
                .username("user")
                .password(passwordEncoder.encode("user123"))
                .enabled(true)
                .roles(Set.of("ROLE_USER"))
                .build();

        userRepository.save(admin);
        userRepository.save(user);

        log.info("=== Sample Users Created ===");
        log.info("Admin - username: admin, password: admin123");
        log.info("User - username: user, password: user123");
        log.info("===========================");
    }
}