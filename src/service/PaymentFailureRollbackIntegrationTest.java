package com.example.ecommerce.service;

import com.example.ecommerce.service.payment.PaymentProcessor;
import com.example.ecommerce.service.payment.PaymentService;
import com.example.ecommerce.dto.order.CheckoutRequest;
import com.example.ecommerce.dto.order.OrderItemRequest;
import com.example.ecommerce.model.Customer;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.repository.CustomerRepository;
import com.example.ecommerce.repository.InvoiceRepository;
import com.example.ecommerce.repository.OrderItemRepository;
import com.example.ecommerce.repository.PaymentRepository;
import com.example.ecommerce.repository.ProductRepository;
import com.example.ecommerce.repository.SalesOrderRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.security.authentication.TestingAuthenticationToken;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest
class PaymentFailureRollbackIntegrationTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private SalesOrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private InvoiceRepository invoiceRepository;

    @MockitoBean
    private PaymentProcessor paymentProcessor;

    @Test
    void checkoutShouldRollbackEverythingWhenPaymentFails() {

        // Find an existing customer.
        Customer customer = customerRepository.findAll()
                .stream()
                .findFirst()
                .orElseThrow(() ->
                        new AssertionError("No existing customer was found."));

        // Find an existing product with available inventory.
        Product product = productRepository.findAll()
                .stream()
                .filter(p -> p.getQuantity() != null && p.getQuantity() > 0)
                .findFirst()
                .orElseThrow(() ->
                        new AssertionError(
                                "No product with available inventory was found."));

        Integer productId = product.getProductId();
        Integer originalInventory = product.getQuantity();

        // Record database counts before checkout.
        long ordersBefore = orderRepository.count();
        long itemsBefore = orderItemRepository.count();
        long paymentsBefore = paymentRepository.count();
        long invoicesBefore = invoiceRepository.count();

        // Simulate a declined credit-card payment.
        PaymentService failingPaymentService = mock(PaymentService.class);

        when(paymentProcessor.getService("CREDIT_CARD"))
                .thenReturn(failingPaymentService);

        when(failingPaymentService.processPayment(any(BigDecimal.class)))
                .thenReturn(new PaymentService.PaymentResult(
                        false,
                        null,
                        "Simulated payment decline for rollback testing."
                ));

        // Prepare a valid checkout request using existing records.
        CheckoutRequest request = new CheckoutRequest(
                customer.getCustomerId(),
                "CREDIT_CARD",
                List.of(new OrderItemRequest(productId, 1))
        );

        // Use an authenticated administrator for this integration test.
        TestingAuthenticationToken authentication =
                new TestingAuthenticationToken(
                        "rollback-test-admin",
                        null,
                        "ROLE_ADMIN"
                );

// The payment failure should cause checkout to throw an exception.
        assertThrows(
                IllegalStateException.class,
                () -> orderService.checkout(request, authentication)
        );

        // Reload the product and verify inventory was restored.
        Product productAfter = productRepository.findById(productId)
                .orElseThrow();

        assertEquals(
                originalInventory,
                productAfter.getQuantity(),
                "Inventory should be unchanged after payment failure."
        );

        // Verify that no transaction records were committed.
        assertEquals(
                ordersBefore,
                orderRepository.count(),
                "No new order should be committed."
        );

        assertEquals(
                itemsBefore,
                orderItemRepository.count(),
                "No new order item should be committed."
        );

        assertEquals(
                paymentsBefore,
                paymentRepository.count(),
                "No payment should be committed."
        );

        assertEquals(
                invoicesBefore,
                invoiceRepository.count(),
                "No invoice should be committed."
        );
    }
}