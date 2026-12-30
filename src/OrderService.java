package com.example.ecommerce.service;

import com.example.ecommerce.dto.order.*;
import com.example.ecommerce.model.*;
import com.example.ecommerce.repository.*;
import com.example.ecommerce.service.payment.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.util.UUID;

@Service
public class OrderService {

    private final CustomerOwnershipService customerOwnershipService;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final SalesOrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PaymentRepository paymentRepository;
    private final InvoiceRepository invoiceRepository;
    private final PaymentProcessor paymentProcessor;
    private final QuebecTaxCalculator quebecTaxCalculator;

    public OrderService(
            CustomerOwnershipService customerOwnershipService, CustomerRepository customerRepository,
            ProductRepository productRepository,
            SalesOrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            PaymentRepository paymentRepository,
            InvoiceRepository invoiceRepository,
            PaymentProcessor paymentProcessor,
            QuebecTaxCalculator quebecTaxCalculator) {

        this.customerOwnershipService = customerOwnershipService;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.paymentRepository = paymentRepository;
        this.invoiceRepository = invoiceRepository;
        this.paymentProcessor = paymentProcessor;
        this.quebecTaxCalculator = quebecTaxCalculator;
    }

    @Transactional
    public CheckoutResponse checkout(
            CheckoutRequest request,
            Authentication authentication) {

        Customer customer = customerOwnershipService.requireCheckoutCustomer(
                authentication,
                request.customerId()
        );

        PaymentService paymentService =
                paymentProcessor.getService(request.paymentMethod());

        SalesOrder order = new SalesOrder();
        order.setCustomer(customer);
        order.setOrderStatus("PENDING");

        BigDecimal subtotal = BigDecimal.ZERO;

        // Calculate prices from the database, never from client-supplied prices.
        for (OrderItemRequest itemRequest : request.items()) {

            Product product = productRepository.findById(itemRequest.productId())
                    .orElseThrow(() ->
                            new IllegalArgumentException("Product not found."));

            int changed = productRepository.deductInventory(
                    product.getProductId(),
                    itemRequest.quantity()
            );

            if (changed != 1) {
                throw new IllegalArgumentException(
                        "Insufficient inventory for product: "
                                + product.getProductName()
                );
            }

            BigDecimal lineTotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(itemRequest.quantity()));

            subtotal = subtotal.add(lineTotal);
        }

        QuebecTaxCalculator.TaxBreakdown taxes =
                quebecTaxCalculator.calculate(subtotal);

        BigDecimal gstAmount = taxes.gstAmount();
        BigDecimal qstAmount = taxes.qstAmount();
        BigDecimal tax = taxes.totalTax();
        BigDecimal total = taxes.total();

        order.setSubtotal(taxes.subtotal());
        order.setGstAmount(gstAmount);
        order.setQstAmount(qstAmount);
        order.setTax(tax);
        order.setTotal(total);

        order = orderRepository.saveAndFlush(order);

        // Create order details after inventory has been reserved.
        for (OrderItemRequest itemRequest : request.items()) {

            Product product = productRepository.findById(itemRequest.productId())
                    .orElseThrow(() ->
                            new IllegalArgumentException("Product not found."));

            OrderItem orderItem = new OrderItem();
            orderItem.setSalesOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(itemRequest.quantity());
            orderItem.setUnitPrice(product.getPrice());

            orderItemRepository.save(orderItem);
        }

        PaymentService.PaymentResult paymentResult =
                paymentService.processPayment(order.getTotal());

        if (!paymentResult.successful()) {
            throw new IllegalStateException(
                    "Payment failed: " + paymentResult.message()
            );
        }

        Payment payment = new Payment();
        payment.setSalesOrder(order);
        payment.setPaymentMethod(request.paymentMethod());
        payment.setPaymentAmount(order.getTotal());
        payment.setPaymentStatus("SUCCESS");
        payment.setTransactionReference(
                paymentResult.transactionReference()
        );

        paymentRepository.save(payment);

        order.setOrderStatus("COMPLETED");
        orderRepository.save(order);

        Invoice invoice = new Invoice();
        invoice.setSalesOrder(order);
        invoice.setInvoiceNumber("INV-" + UUID.randomUUID());
        invoice.setSubtotal(taxes.subtotal());
        invoice.setGstAmount(gstAmount);
        invoice.setQstAmount(qstAmount);
        invoice.setTaxAmount(tax);
        invoice.setTotalAmount(total);
        invoice.setInvoiceStatus("ISSUED");

        invoiceRepository.save(invoice);

        return new CheckoutResponse(
                order.getOrderId(),
                order.getOrderStatus(),
                taxes.subtotal(),
                gstAmount,
                qstAmount,
                tax,
                total,
                payment.getPaymentStatus(),
                payment.getTransactionReference()
        );
    }

    @Transactional(readOnly = true)
    public OrderDetailsResponse getOrder(
            Integer id,
            Authentication authentication) {

        SalesOrder order = customerOwnershipService.requireAccessibleOrder(
                authentication,
                id
        );

        return new OrderDetailsResponse(
                order.getOrderId(),
                order.getCustomer().getCustomerId(),
                order.getOrderDate(),
                order.getOrderStatus(),
                order.getSubtotal(),
                order.getGstAmount(),
                order.getQstAmount(),
                order.getTax(),
                order.getTotal()
        );
    }
}