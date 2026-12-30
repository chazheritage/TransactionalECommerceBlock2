package com.example.ecommerce.service.payment;

import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class PaymentProcessor {

    private final List<PaymentService> paymentServices;

    public PaymentProcessor(List<PaymentService> paymentServices) {
        this.paymentServices = paymentServices;
    }

    public PaymentService getService(String method) {

        return paymentServices.stream()
                .filter(service ->
                        service.getPaymentMethod().equalsIgnoreCase(method))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException("Unsupported payment method."));
    }
}