package com.example.ecommerce.controller;

import com.example.ecommerce.dto.auth.AuthResponse;
import com.example.ecommerce.dto.auth.RegisterRequest;
import com.example.ecommerce.model.AppUser;
import com.example.ecommerce.repository.AppUserRepository;
import com.example.ecommerce.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final AppUserRepository userRepository;

    public AuthController(
            AuthService authService,
            AppUserRepository userRepository) {

        this.authService = authService;
        this.userRepository = userRepository;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public AuthResponse register(
            @Valid @RequestBody RegisterRequest request) {

        String username = authService.registerCustomer(request);

        return new AuthResponse("Customer account registered successfully", username);
    }

    @GetMapping("/me")
    @Transactional(readOnly = true)
    public AuthResponse currentUser(Authentication authentication) {

        AppUser account = userRepository
                .findByUsername(authentication.getName())
                .orElseThrow(() ->
                        new IllegalStateException("Authenticated account was not found.")
                );

        Integer customerId = account.getCustomer() == null ? null : account.getCustomer().getCustomerId();

        return new AuthResponse("Authenticated successfully", account.getUsername(), customerId);
    }
}