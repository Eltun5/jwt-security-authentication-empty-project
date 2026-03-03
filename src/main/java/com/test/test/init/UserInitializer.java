package com.test.test.init;

import com.test.test.modul.User;
import com.test.test.modul.enums.Role;
import com.test.test.service.interfaces.UserService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserInitializer {
    private final UserService userService;

    private final PasswordEncoder passwordEncoder;

    @Value("${admin.username}")
    private String adminUserName;

    @Value("${admin.email}")
    private String adminEmail;

    @Value("${admin.password}")
    private String adminPassword;

    @PostConstruct
    public void init() {
        if (!userService.existsByRole(Role.ADMIN)) {
            User admin = User.builder()
                    .username(adminUserName)
                    .email(adminEmail)
                    .password(passwordEncoder.encode(adminPassword))
                    .role(Role.ADMIN)
                    .build();

            admin = userService.save(admin);

            log.info("Admin created :{}", admin);
        }
    }
}
