package com.example.ecommerce.controller;

import com.example.ecommerce.dto.auth.AuthResponse;
import com.example.ecommerce.dto.auth.RegisterRequest;
import com.example.ecommerce.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // Only administrators can register customer accounts.
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public AuthResponse register(
            @Valid @RequestBody RegisterRequest request) {

        String username = authService.registerCustomer(request);

        return new AuthResponse(
                "Customer account registered successfully",
                username
        );
    }

    // Authenticated users can retrieve their own username.
    @GetMapping("/me")
    public AuthResponse currentUser(Authentication authentication) {

        return new AuthResponse(
                "Authenticated successfully",
                authentication.getName()
        );
    }
}