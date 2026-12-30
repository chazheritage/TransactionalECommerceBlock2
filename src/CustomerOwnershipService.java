package com.example.ecommerce.service;

import com.example.ecommerce.model.AppUser;
import com.example.ecommerce.model.Customer;
import com.example.ecommerce.model.SalesOrder;
import com.example.ecommerce.repository.AppUserRepository;
import com.example.ecommerce.repository.CustomerRepository;
import com.example.ecommerce.repository.SalesOrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class CustomerOwnershipService {

    private final AppUserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final SalesOrderRepository orderRepository;

    public CustomerOwnershipService(
            AppUserRepository userRepository,
            CustomerRepository customerRepository,
            SalesOrderRepository orderRepository) {

        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.orderRepository = orderRepository;
    }

    public Customer requireCheckoutCustomer(
            Authentication authentication,
            Integer requestedCustomerId) {

        requireAuthenticated(authentication);

        if (isAdmin(authentication)) {
            return customerRepository.findById(requestedCustomerId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Customer not found."
                    ));
        }

        AppUser account = findAuthenticatedAccount(authentication);

        Customer linkedCustomer = account.getCustomer();

        if (linkedCustomer == null ||
                !Objects.equals(
                        linkedCustomer.getCustomerId(),
                        requestedCustomerId)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot place an order for another customer."
            );
        }

        return linkedCustomer;
    }

    public SalesOrder requireAccessibleOrder(
            Authentication authentication,
            Integer orderId) {

        requireAuthenticated(authentication);

        SalesOrder order = orderRepository.findWithCustomerByOrderId(orderId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found."));

        if (isAdmin(authentication)) {
            return order;
        }

        AppUser account = findAuthenticatedAccount(authentication);

        Customer linkedCustomer = account.getCustomer();

        if (linkedCustomer == null || order.getCustomer() == null || !Objects.equals(linkedCustomer.getCustomerId(), order.getCustomer().getCustomerId())) {

            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot access another customer's order.");
        }

        return order;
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