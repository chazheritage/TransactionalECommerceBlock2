package com.example.ecommerce.controller;

import com.example.ecommerce.dto.order.CheckoutRequest;
import com.example.ecommerce.dto.order.CheckoutResponse;
import com.example.ecommerce.model.SalesOrder;
import com.example.ecommerce.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.example.ecommerce.dto.order.OrderDetailsResponse;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Customers and administrators can submit checkout requests.
    @PostMapping("/checkout")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public CheckoutResponse checkout(
            @Valid @RequestBody CheckoutRequest request,
            Authentication authentication) {

        return orderService.checkout(request, authentication);
    }

    // Customers and administrators can request an order.
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public OrderDetailsResponse getOrder(
            @PathVariable Integer id,
            Authentication authentication) {

        return orderService.getOrder(id, authentication);
    }
}