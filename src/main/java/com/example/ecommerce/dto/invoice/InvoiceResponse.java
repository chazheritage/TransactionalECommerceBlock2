package com.example.ecommerce.dto.invoice;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record InvoiceResponse(
        Integer invoiceId,
        Integer orderId,
        String invoiceNumber,
        LocalDateTime invoiceDate,
        BigDecimal subtotal,
        BigDecimal gstAmount,
        BigDecimal qstAmount,
        BigDecimal taxAmount,
        BigDecimal totalAmount,
        String invoiceStatus
) {
}