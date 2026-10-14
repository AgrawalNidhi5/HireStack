package com.hirestack.config;

import com.hirestack.entity.Role;
import com.hirestack.entity.User;
import com.hirestack.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataSeederConfig {

    private static final Logger logger = LoggerFactory.getLogger(DataSeederConfig.class);

    @Bean
    public CommandLineRunner seedDefaultAdmin(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {
            String adminEmail = "admin@hirestack.com";
            if (!userRepository.existsByEmail(adminEmail)) {
                User admin = new User(
                        "System Administrator",
                        adminEmail,
                        passwordEncoder.encode("REMOVED_ADMIN_PASSWORD"),
                        Role.ADMIN
                );
                userRepository.save(admin);
                logger.info("Default administrator account initialized: {}", adminEmail);
            }
        };
    }
}
