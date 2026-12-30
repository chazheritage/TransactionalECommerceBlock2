package com.example.ecommerce.service.payment;

import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.UUID;

@Service("creditCardPaymentService")
public class CreditCardPaymentServiceImpl implements PaymentService {

    @Override
    public String getPaymentMethod() {
        return "CREDIT_CARD";
    }

    @Override
    public PaymentResult processPayment(BigDecimal amount) {

        if (amount == null || amount.signum() <= 0) {
            return new PaymentResult(
                    false, null, "Invalid credit card payment amount."
            );
        }

        return new PaymentResult(
                true,
                "CC-" + UUID.randomUUID(),
                "Simulated credit card payment approved."
        );
    }
}