package com.example.ecommerce.service.payment;

import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.UUID;

@Service("bankPaymentService")
public class BankPaymentServiceImpl implements PaymentService {

    @Override
    public String getPaymentMethod() {
        return "BANK_TRANSFER";
    }

    @Override
    public PaymentResult processPayment(BigDecimal amount) {

        if (amount == null || amount.signum() <= 0) {
            return new PaymentResult(
                    false, null, "Invalid bank transfer amount."
            );
        }

        return new PaymentResult(
                true,
                "BANK-" + UUID.randomUUID(),
                "Simulated bank transfer accepted."
        );
    }
}