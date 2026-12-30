package com.example.ecommerce.dto.product;

import java.math.BigDecimal;

public record ProductResponse(
        Integer productId,
        String sku,
        String productName,
        String description,
        BigDecimal price,
        Integer quantity,
        String productStatus,
        Integer vendorId
) {}