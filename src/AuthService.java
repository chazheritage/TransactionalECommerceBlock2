package com.example.ecommerce.service;

import com.example.ecommerce.dto.auth.RegisterRequest;
import com.example.ecommerce.model.AppRole;
import com.example.ecommerce.model.AppUser;
import com.example.ecommerce.model.AppUserRole;
import com.example.ecommerce.model.Customer;
import com.example.ecommerce.repository.AppRoleRepository;
import com.example.ecommerce.repository.AppUserRepository;
import com.example.ecommerce.repository.AppUserRoleRepository;
import com.example.ecommerce.repository.CustomerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final AppUserRepository userRepository;
    private final AppRoleRepository roleRepository;
    private final AppUserRoleRepository userRoleRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            AppUserRepository userRepository,
            AppRoleRepository roleRepository,
            AppUserRoleRepository userRoleRepository,
            CustomerRepository customerRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public String registerCustomer(RegisterRequest request) {

        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Username already exists");
        }

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Email already exists");
        }

        Customer customer = customerRepository.findById(
                        request.getCustomerId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Customer not found"));

        if (userRepository.existsByCustomer_CustomerId(
                request.getCustomerId())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This customer already has a registered account"
            );
        }

        AppRole customerRole = roleRepository.findByRoleName("CUSTOMER")
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "CUSTOMER role is missing from the database"));

        AppUser account = new AppUser();
        account.setUsername(request.getUsername());
        account.setEmail(request.getEmail());
        account.setPasswordHash(
                passwordEncoder.encode(request.getPassword()));
        account.setCustomer(customer);
        account.setIsActive(true);

        AppUser savedAccount = userRepository.save(account);

        AppUserRole userRole = new AppUserRole();
        userRole.setUser(savedAccount);
        userRole.setRole(customerRole);

        userRoleRepository.save(userRole);

        return savedAccount.getUsername();
    }
}