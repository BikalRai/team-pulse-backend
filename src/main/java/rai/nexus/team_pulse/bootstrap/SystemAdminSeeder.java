package rai.nexus.team_pulse.bootstrap;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import rai.nexus.team_pulse.modules.user.entity.User;
import rai.nexus.team_pulse.modules.user.enums.Role;
import rai.nexus.team_pulse.modules.user.repository.UserRepository;

@Slf4j
@Component
@RequiredArgsConstructor
public class SystemAdminSeeder implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.security.admin.email}")
    private String adminEmail;

    @Value("${app.security.admin.password}")
    private String adminPassword;

    @Override
    public void run(ApplicationArguments args) throws Exception {

        if(userRepository.existsByRole(Role.SUPER_ADMIN)) {
            log.info("System admin already exists");
            return;
        }

        log.debug("Seeding system admin");
        User admin = User.builder()
                .email(adminEmail)
                .password(passwordEncoder.encode(adminPassword))
                .role(Role.SUPER_ADMIN)
                .build();

        userRepository.save(admin);

        log.info("System admin seeded successfully");
    }
}
