package com.example.ecommerce.service;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class QuebecTaxCalculatorTest {

    private final QuebecTaxCalculator calculator =
            new QuebecTaxCalculator();

    @Test
    void calculatesQuebecTaxesOnOneHundredDollars() {

        QuebecTaxCalculator.TaxBreakdown result =
                calculator.calculate(new BigDecimal("100.00"));

        assertEquals(new BigDecimal("100.00"), result.subtotal());
        assertEquals(new BigDecimal("5.00"), result.gstAmount());
        assertEquals(new BigDecimal("9.98"), result.qstAmount());
        assertEquals(new BigDecimal("14.98"), result.totalTax());
        assertEquals(new BigDecimal("114.98"), result.total());
    }

    @Test
    void calculatesTaxesOnProductPriceWithRounding() {

        QuebecTaxCalculator.TaxBreakdown result =
                calculator.calculate(new BigDecimal("49.99"));

        assertEquals(new BigDecimal("2.50"), result.gstAmount());
        assertEquals(new BigDecimal("4.99"), result.qstAmount());
        assertEquals(new BigDecimal("7.49"), result.totalTax());
        assertEquals(new BigDecimal("57.48"), result.total());
    }

    @Test
    void rejectsNegativeSubtotal() {

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculate(new BigDecimal("-1.00"))
        );
    }

    @Test
    void rejectsNullSubtotal() {

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculate(null)
        );
    }
}