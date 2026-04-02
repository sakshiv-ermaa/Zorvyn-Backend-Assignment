package com.finance.backend.config;

import com.finance.backend.entity.User;
import com.finance.backend.enums.Role;
import com.finance.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seeds the database with a default admin user on first startup.
 *
 * Default credentials:
 *   Email   : admin@finance.local
 *   Password: admin123
 *
 * Change these immediately in a real deployment.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail("admin@finance.local")) {
            User admin = User.builder()
                    .name("System Admin")
                    .email("admin@finance.local")
                    .password(passwordEncoder.encode("admin123"))
                    .role(Role.ADMIN)
                    .active(true)
                    .build();
            userRepository.save(admin);
            log.info("========================================================");
            log.info("  Default admin user created.");
            log.info("  Email   : admin@finance.local");
            log.info("  Password: admin123");
            log.info("  IMPORTANT: Change this password before going live!");
            log.info("========================================================");
        }

        // Seed a sample analyst for testing
        if (!userRepository.existsByEmail("analyst@finance.local")) {
            User analyst = User.builder()
                    .name("Sample Analyst")
                    .email("analyst@finance.local")
                    .password(passwordEncoder.encode("analyst123"))
                    .role(Role.ANALYST)
                    .active(true)
                    .build();
            userRepository.save(analyst);
            log.info("Sample analyst user created: analyst@finance.local / analyst123");
        }

        // Seed a sample viewer for testing
        if (!userRepository.existsByEmail("viewer@finance.local")) {
            User viewer = User.builder()
                    .name("Sample Viewer")
                    .email("viewer@finance.local")
                    .password(passwordEncoder.encode("viewer123"))
                    .role(Role.VIEWER)
                    .active(true)
                    .build();
            userRepository.save(viewer);
            log.info("Sample viewer user created: viewer@finance.local / viewer123");
        }
    }
}
