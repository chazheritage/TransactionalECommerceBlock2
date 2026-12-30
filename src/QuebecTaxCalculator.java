package com.example.ecommerce.service;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class QuebecTaxCalculator {

    private static final BigDecimal GST_RATE =
            new BigDecimal("0.05");

    private static final BigDecimal QST_RATE =
            new BigDecimal("0.09975");

    private static final int MONEY_SCALE = 2;

    public TaxBreakdown calculate(BigDecimal subtotal) {

        if (subtotal == null || subtotal.signum() < 0) {
            throw new IllegalArgumentException(
                    "Subtotal cannot be null or negative.");
        }

        BigDecimal roundedSubtotal =
                subtotal.setScale(MONEY_SCALE, RoundingMode.HALF_UP);

        BigDecimal gst = roundedSubtotal
                .multiply(GST_RATE)
                .setScale(MONEY_SCALE, RoundingMode.HALF_UP);

        BigDecimal qst = roundedSubtotal
                .multiply(QST_RATE)
                .setScale(MONEY_SCALE, RoundingMode.HALF_UP);

        BigDecimal totalTax = gst.add(qst)
                .setScale(MONEY_SCALE, RoundingMode.HALF_UP);

        BigDecimal total = roundedSubtotal.add(totalTax)
                .setScale(MONEY_SCALE, RoundingMode.HALF_UP);

        return new TaxBreakdown(roundedSubtotal, gst, qst, totalTax, total);
    }

    public record TaxBreakdown(
            BigDecimal subtotal,
            BigDecimal gstAmount,
            BigDecimal qstAmount,
            BigDecimal totalTax,
            BigDecimal total
    ) {}
}