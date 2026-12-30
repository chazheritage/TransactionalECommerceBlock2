package com.example.ecommerce.controller;

import com.example.ecommerce.dto.payment.PaymentResponse;
import com.example.ecommerce.model.Payment;
import com.example.ecommerce.repository.PaymentRepository;
import com.example.ecommerce.service.CustomerOwnershipService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentRepository paymentRepository;
    private final CustomerOwnershipService customerOwnershipService;

    public PaymentController(
            PaymentRepository paymentRepository,
            CustomerOwnershipService customerOwnershipService) {

        this.paymentRepository = paymentRepository;
        this.customerOwnershipService = customerOwnershipService;
    }

    @GetMapping("/order/{orderId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentsByOrder(
            @PathVariable Integer orderId,
            Authentication authentication) {

        // Verify that this user is allowed to access the requested order.
        customerOwnershipService.requireAccessibleOrder(
                authentication,
                orderId
        );

        List<Payment> payments =
                paymentRepository.findBySalesOrderOrderId(orderId);

        if (payments.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No payments found for this order."
            );
        }

        return payments.stream()
                .map(payment -> new PaymentResponse(
                        payment.getPaymentId(),
                        orderId,
                        payment.getPaymentMethod(),
                        payment.getPaymentAmount(),
                        payment.getPaymentStatus(),
                        payment.getTransactionReference(),
                        payment.getPaymentDate()
                ))
                .toList();
    }
}