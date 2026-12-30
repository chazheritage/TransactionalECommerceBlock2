package com.example.ecommerce.service.payment;

import java.math.BigDecimal;

public interface PaymentService {

    String getPaymentMethod();

    PaymentResult processPayment(BigDecimal amount);

    record PaymentResult(
            boolean successful,
            String transactionReference,
            String message
    ) {}
}