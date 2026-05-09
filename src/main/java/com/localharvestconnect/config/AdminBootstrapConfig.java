package com.localharvestconnect.config;

import com.localharvestconnect.models.User;
import com.localharvestconnect.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Ensures default local accounts exist for dev startup.
 */
@Configuration
public class AdminBootstrapConfig {

    @Bean
    ApplicationRunner adminBootstrapRunner(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.username:admin}") String adminUsername,
            @Value("${app.admin.password:admin123}") String adminPassword,
            @Value("${app.admin.full-name:System Administrator}") String adminFullName,
            @Value("${app.admin.email:}") String adminEmail,
            @Value("${app.buyer.username:buyer}") String buyerUsername,
            @Value("${app.buyer.password:buyer123}") String buyerPassword,
            @Value("${app.buyer.full-name:Demo Buyer}") String buyerFullName,
            @Value("${app.buyer.email:buyer@localharvestconnect.test}") String buyerEmail) {

        return args -> {
            if (!userRepository.existsByUsername(adminUsername)) {
                User admin = new User(
                        adminFullName,
                        adminUsername,
                        passwordEncoder.encode(adminPassword),
                        User.Role.ADMIN
                );
                admin.setVerified(true);
                admin.setActive(true);
                if (!adminEmail.isBlank()) {
                    admin.setEmail(adminEmail);
                }

                userRepository.save(admin);
            }

            if (!userRepository.existsByUsername(buyerUsername)) {
                User buyer = new User(
                        buyerFullName,
                        buyerUsername,
                        passwordEncoder.encode(buyerPassword),
                        User.Role.BUYER
                );
                buyer.setVerified(true);
                buyer.setActive(true);
                if (!buyerEmail.isBlank()) {
                    buyer.setEmail(buyerEmail);
                }

                userRepository.save(buyer);
            }
        };
    }
}
