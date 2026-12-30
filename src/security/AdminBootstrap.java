package com.example.ecommerce.security;

import com.example.ecommerce.model.AppRole;
import com.example.ecommerce.model.AppUser;
import com.example.ecommerce.model.AppUserRole;
import com.example.ecommerce.repository.AppRoleRepository;
import com.example.ecommerce.repository.AppUserRepository;
import com.example.ecommerce.repository.AppUserRoleRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@ConditionalOnProperty(
        prefix = "app.bootstrap-admin",
        name = "enabled",
        havingValue = "true"
)
public class AdminBootstrap {

    @Bean
    public ApplicationRunner createAdminAccount(
            AppUserRepository userRepository,
            AppRoleRepository roleRepository,
            AppUserRoleRepository userRoleRepository,
            PasswordEncoder passwordEncoder,
            org.springframework.core.env.Environment environment) {

        return args -> {

            String username = environment.getRequiredProperty(
                    "app.bootstrap-admin.username");

            String email = environment.getRequiredProperty(
                    "app.bootstrap-admin.email");

            String password = environment.getRequiredProperty(
                    "app.bootstrap-admin.password");

            if (username.isBlank() || email.isBlank()
                    || password.length() < 8) {
                throw new IllegalStateException(
                        "Administrator credentials are missing or invalid.");
            }

            if (userRepository.findByUsername(username).isPresent()) {
                throw new IllegalStateException(
                        "Administrator username already exists. "
                                + "Choose a different username.");
            }

            if (userRepository.findByEmail(email).isPresent()) {
                throw new IllegalStateException(
                        "Administrator email already exists. "
                                + "Choose a different email address.");
            }

            AppRole adminRole = roleRepository.findByRoleName("ADMIN")
                    .orElseThrow(() -> new IllegalStateException(
                            "ADMIN role does not exist in AppRole."));

            AppUser admin = new AppUser();

            admin.setUsername(username);
            admin.setEmail(email);
            admin.setPasswordHash(passwordEncoder.encode(password));
            admin.setIsActive(true);

            // Customer and Vendor associations remain NULL.
            admin.setCustomer(null);

            admin = userRepository.save(admin);

            AppUserRole adminUserRole = new AppUserRole();
            adminUserRole.setUser(admin);
            adminUserRole.setRole(adminRole);

            userRoleRepository.save(adminUserRole);

            System.out.println(
                    "Administrator account successfully created: "
                            + username);
        };
    }
}