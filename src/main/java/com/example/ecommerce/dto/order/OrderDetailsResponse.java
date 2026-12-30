package com.example.ecommerce.dto.order;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderDetailsResponse(
        Integer orderId,
        Integer customerId,
        LocalDateTime orderDate,
        String orderStatus,
        BigDecimal subtotal,
        BigDecimal gstAmount,
        BigDecimal qstAmount,
        BigDecimal tax,
        BigDecimal total
) {
}