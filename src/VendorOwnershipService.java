package com.example.ecommerce.service;

import com.example.ecommerce.model.AppUser;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.model.Vendor;
import com.example.ecommerce.repository.AppUserRepository;
import com.example.ecommerce.repository.VendorRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class VendorOwnershipService {

    private final AppUserRepository userRepository;
    private final VendorRepository vendorRepository;

    public VendorOwnershipService(
            AppUserRepository userRepository,
            VendorRepository vendorRepository) {

        this.userRepository = userRepository;
        this.vendorRepository = vendorRepository;
    }

    public Vendor requireVendorAccess(
            Authentication authentication,
            Integer requestedVendorId) {

        requireAuthenticated(authentication);

        if (isAdmin(authentication)) {
            return vendorRepository.findById(requestedVendorId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Vendor not found."
                    ));
        }

        AppUser account = findAuthenticatedAccount(authentication);

        Vendor linkedVendor = account.getVendor();

        if (linkedVendor == null ||
                !Objects.equals(
                        linkedVendor.getVendorId(),
                        requestedVendorId)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot manage products for another vendor."
            );
        }

        return linkedVendor;
    }

    public void requireProductAccess(
            Authentication authentication,
            Product product) {

        requireAuthenticated(authentication);

        if (isAdmin(authentication)) {
            return;
        }

        AppUser account = findAuthenticatedAccount(authentication);

        Vendor linkedVendor = account.getVendor();

        if (linkedVendor == null ||
                product.getVendor() == null ||
                !Objects.equals(
                        linkedVendor.getVendorId(),
                        product.getVendor().getVendorId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot modify another vendor's product."
            );
        }
    }

    private AppUser findAuthenticatedAccount(
            Authentication authentication) {

        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Authenticated account was not found."
                ));
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));
    }

    private void requireAuthenticated(Authentication authentication) {
        if (authentication == null ||
                !authentication.isAuthenticated()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication is required."
            );
        }
    }
}