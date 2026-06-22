package com.gms.backend.superadmin.userAccess.config;

import com.gms.backend.superadmin.userAccess.entity.Role;
import com.gms.backend.superadmin.userAccess.entity.User;
import com.gms.backend.superadmin.userAccess.entity.UserRole;
import com.gms.backend.superadmin.userAccess.repository.RoleRepository;
import com.gms.backend.superadmin.userAccess.repository.UserRepository;
import com.gms.backend.superadmin.userAccess.repository.UserRoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seeder.admin-email:admin@gms.com}")
    private String adminEmail;

    @Value("${app.seeder.admin-password}")
    private String adminPassword;

    @Value("${app.seeder.admin-full-name:System Administrator}")
    private String adminFullName;

    @Value("${app.seeder.default-validity-days:365}")
    private int adminValidityDays;

    @Override
    @Transactional
    public void run(String... args) {
        seedRoles();
        seedAdminUser();
        log.info("Data seeding completed successfully");
    }

    private void seedRoles() {
        if (roleRepository.count() > 0) {
            log.info("Roles already seeded, skipping...");
            return;
        }

        List<Role> roles = Arrays.asList(
                Role.builder()
                        .id(UUID.randomUUID())
                        .name("Super Admin")
                        .slug("super-admin")
                        .description("Full system access")
                        .permissions("[\"*\"]")
                        .isSystem(true)
                        .build(),
                Role.builder()
                        .id(UUID.randomUUID())
                        .name("Branch Admin")
                        .slug("branch-admin")
                        .description("Manages users and branches")
                        .permissions("[\"users.read\",\"users.create\",\"users.update\",\"branches.read\",\"branches.manage\"]")
                        .isSystem(true)
                        .build(),
                Role.builder()
                        .id(UUID.randomUUID())
                        .name("Regional Manager")
                        .slug("regional-manager")
                        .description("Oversees multiple branches")
                        .permissions("[\"users.read\",\"reports.read\",\"branches.read\",\"branches.manage\"]")
                        .isSystem(true)
                        .build(),
                Role.builder()
                        .id(UUID.randomUUID())
                        .name("Service Manager")
                        .slug("service-manager")
                        .description("Manages service operations")
                        .permissions("[\"services.read\",\"services.manage\",\"appointments.read\",\"appointments.manage\"]")
                        .isSystem(true)
                        .build()
        );

        roleRepository.saveAll(roles);
        log.info("Seeded {} roles", roles.size());
    }

    private void seedAdminUser() {
        User existingAdmin = userRepository.findByEmail(adminEmail.toLowerCase()).orElse(null);

        if (existingAdmin != null) {
            if (adminPassword != null && !adminPassword.isBlank() &&
                    existingAdmin.getPasswordHash() != null &&
                    !passwordEncoder.matches(adminPassword, existingAdmin.getPasswordHash())) {
                existingAdmin.setPasswordHash(passwordEncoder.encode(adminPassword));
                existingAdmin.setPassword(adminPassword);
                log.info("Updated admin user password: {}", adminEmail);
            }
            existingAdmin.setMustChangePassword(false);
            userRepository.save(existingAdmin);
            return;
        }

        Role superAdminRole = roleRepository.findBySlug("super-admin")
                .orElseThrow(() -> new RuntimeException("Super Admin role not found"));

        UUID userId = UUID.randomUUID();
        String userCode = "USR-" + userId.toString().substring(0, 8).toUpperCase();

        User admin = User.builder()
                .id(userId)
                .userCode(userCode)
                .fullName(adminFullName)
                .email(adminEmail.toLowerCase())
                .password(adminPassword)
                .passwordHash(passwordEncoder.encode(adminPassword))
                .role(superAdminRole.getName())
                .status("ACTIVE")
                .mustChangePassword(false)
                .validityDays(adminValidityDays)
                .validityExpiresAt(LocalDateTime.now().plusDays(adminValidityDays))
                .isLocked(false)
                .mfaEnabled(false)
                .loyaltyPts(0)
                .build();

        admin = userRepository.save(admin);

        UserRole userRole = UserRole.builder()
                .id(UUID.randomUUID())
                .userId(admin.getId())
                .roleId(superAdminRole.getId())
                .build();
        userRoleRepository.save(userRole);

        log.info("Seeded admin user: {} ({})", adminEmail, admin.getUserCode());
    }
}
