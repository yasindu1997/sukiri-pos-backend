package lk.acpt.sukiri_pos.seed;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import lk.acpt.sukiri_pos.entity.User;
import lk.acpt.sukiri_pos.entity.enums.Role;
import lk.acpt.sukiri_pos.repository.UserRepository;
import lk.acpt.sukiri_pos.service.SettingsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/** Always-on seed: default settings and the first admin account (spec FR-1.7). */
@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SettingsService settingsService;

    @Override
    @Transactional
    public void run(String... args) {
        settingsService.ensureDefaults();
        if (userRepository.count() == 0) {
            User admin = new User();
            admin.setFullName("System Admin");
            admin.setUsername("admin");
            admin.setPasswordHash(passwordEncoder.encode("admin123"));
            admin.setRole(Role.ADMIN);
            admin.setActive(true);
            admin.setMustChangePassword(true);
            userRepository.save(admin);
            log.info("Seeded default admin user 'admin' (password must be changed on first login)");
        }
    }
}
