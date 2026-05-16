package com.example.backend.config;

import com.example.backend.model.AuthProvider;
import com.example.backend.model.ERole;
import com.example.backend.model.Role;
import com.example.backend.model.User;
import com.example.backend.repository.RoleRepository;
import com.example.backend.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class DatabaseInitializer implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DatabaseInitializer.class);

    private final RoleRepository   roleRepo;
    private final UserRepository   userRepo;
    private final PasswordEncoder  encoder;

    @Value("${app.admin.username}")
    private String adminUsername;
    @Value("${app.admin.email}")
    private String adminEmail;
    @Value("${app.admin.password}")
    private String adminPassword;
    @Value("${app.admin.fullName}")
    private String adminFullName;
    @Value("${app.admin.photoUrl}")
    private String adminPhotoUrl;

    public DatabaseInitializer(
            RoleRepository roleRepo,
            UserRepository userRepo,
            PasswordEncoder encoder
    ) {
        this.roleRepo = roleRepo;
        this.userRepo = userRepo;
        this.encoder  = encoder;
    }

    @Override
    public void run(String... args) {
        // 1) seed roles
        for (ERole r : ERole.values()) {
            if (roleRepo.findByName(r).isEmpty()) {
                roleRepo.save(new Role(null, r));
                log.info("Created role: {}", r);
            }
        }

        // 2) seed first-admin if not exists
        if (!userRepo.existsByUsername(adminUsername)) {
            User admin = new User();
            admin.setUsername(adminUsername);
            admin.setEmail(adminEmail);
            admin.setFullName(adminFullName);
            admin.setPhotoUrl(adminPhotoUrl);
            admin.setPassword(encoder.encode(adminPassword));
            admin.setProvider(AuthProvider.LOCAL);
            // give them both USER + ADMIN roles
            var roles = Set.of(
                    roleRepo.findByName(ERole.ROLE_USER).get(),
                    roleRepo.findByName(ERole.ROLE_ADMIN).get()
            );
            admin.setRoles(roles);
            admin.setEmailVerified(true);
            admin.setEnabled(true);
            userRepo.save(admin);
            log.info("Created first-admin user: {}", adminUsername);


        }
    }
}
