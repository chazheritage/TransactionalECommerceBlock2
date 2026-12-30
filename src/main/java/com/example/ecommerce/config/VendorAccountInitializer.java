package com.example.ecommerce.config;

import com.example.ecommerce.model.AppRole;
import com.example.ecommerce.model.AppUser;
import com.example.ecommerce.model.AppUserRole;
import com.example.ecommerce.model.Vendor;
import com.example.ecommerce.repository.AppRoleRepository;
import com.example.ecommerce.repository.AppUserRepository;
import com.example.ecommerce.repository.AppUserRoleRepository;
import com.example.ecommerce.repository.VendorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

@Configuration
@Profile("dev")
public class VendorAccountInitializer {

    private static final Logger logger = LoggerFactory.getLogger(VendorAccountInitializer.class);

    @Bean
    ApplicationRunner createTestVendorAccount(
            AppUserRepository userRepository,
            AppRoleRepository roleRepository,
            AppUserRoleRepository userRoleRepository,
            VendorRepository vendorRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.test-vendor.vendor-id}") Integer vendorId,
            @Value("${app.test-vendor.username}") String username,
            @Value("${app.test-vendor.email}") String email,
            @Value("${app.test-vendor.password}") String password) {

        return args -> initialize(
                userRepository,
                roleRepository,
                userRoleRepository,
                vendorRepository,
                passwordEncoder,
                vendorId,
                username,
                email,
                password
        );
    }

    @Transactional
    public void initialize(
            AppUserRepository userRepository,
            AppRoleRepository roleRepository,
            AppUserRoleRepository userRoleRepository,
            VendorRepository vendorRepository,
            PasswordEncoder passwordEncoder,
            Integer vendorId,
            String username,
            String email,
            String password) {

        Vendor vendor = vendorRepository.findById(vendorId).orElseThrow(() -> new IllegalStateException("Test vendor not found."));

        AppRole vendorRole = roleRepository.findByRoleName("VENDOR").orElseThrow(() -> new IllegalStateException("VENDOR role not found."));

        AppUser account = userRepository.findByUsername(username)
                .orElseGet(() -> {

                    AppUser newAccount = new AppUser();

                    newAccount.setUsername(username);
                    newAccount.setEmail(email);
                    newAccount.setPasswordHash(
                            passwordEncoder.encode(password));
                    newAccount.setVendor(vendor);
                    newAccount.setIsActive(true);

                    return userRepository.save(newAccount);
                });

        if (!account.getEmail().equalsIgnoreCase(email)) {throw new IllegalStateException("Existing test username has a different email.");}

        if (!userRoleRepository.existsByUser_UserIdAndRole_RoleName(account.getUserId(), "VENDOR")) {

            AppUserRole assignment = new AppUserRole();
            assignment.setUser(account);
            assignment.setRole(vendorRole);

            userRoleRepository.save(assignment);
        }

        logger.info("Development vendor account initialized: {}", username);
    }
}