package com.example.ecommerce.dto.payment;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
        Integer paymentId,
        Integer orderId,
        String paymentMethod,
        BigDecimal paymentAmount,
        String paymentStatus,
        String transactionReference,
        LocalDateTime paymentDate
) {
}