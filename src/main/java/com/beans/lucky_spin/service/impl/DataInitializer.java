package com.beans.lucky_spin.service.impl;

import com.beans.lucky_spin.model.Role;
import com.beans.lucky_spin.model.User;
import com.beans.lucky_spin.repository.IUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final IUserRepository iUserRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${luckyspin.admin.email}")
    private String adminEmail;

    @Value("${luckyspin.admin.username}")
    private String adminUsername;

    @Value("${luckyspin.admin.password}")
    private String adminPassword;

    @Override
    public void run(String... args) {
        if (iUserRepository.findByUsername(adminUsername).isEmpty()) {
            User admin = User.builder()
                    .username(adminUsername)
                    .email(adminEmail)
                    .password(passwordEncoder.encode(adminPassword))
                    .role(Role.ADMIN)
                    .isActive(true)
                    .build();

            log.info("Admin account created: {}", adminEmail);
            iUserRepository.save(admin);
        }

    }

}
