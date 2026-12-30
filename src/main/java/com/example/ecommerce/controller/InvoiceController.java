package com.example.ecommerce.controller;

import com.example.ecommerce.dto.invoice.InvoiceResponse;
import com.example.ecommerce.model.Invoice;
import com.example.ecommerce.repository.InvoiceRepository;
import com.example.ecommerce.service.CustomerOwnershipService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    private final InvoiceRepository invoiceRepository;
    private final CustomerOwnershipService customerOwnershipService;

    public InvoiceController(
            InvoiceRepository invoiceRepository,
            CustomerOwnershipService customerOwnershipService) {

        this.invoiceRepository = invoiceRepository;
        this.customerOwnershipService = customerOwnershipService;
    }

    @GetMapping("/order/{orderId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    @Transactional(readOnly = true)
    public InvoiceResponse getInvoiceByOrder(
            @PathVariable Integer orderId,
            Authentication authentication) {

        // Verify that this user is allowed to access the requested order.
        customerOwnershipService.requireAccessibleOrder(
                authentication,
                orderId
        );

        Invoice invoice = invoiceRepository
                .findBySalesOrderOrderId(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Invoice not found for this order."
                ));

        return new InvoiceResponse(
                invoice.getInvoiceId(),
                orderId,
                invoice.getInvoiceNumber(),
                invoice.getInvoiceDate(),
                invoice.getSubtotal(),
                invoice.getGstAmount(),
                invoice.getQstAmount(),
                invoice.getTaxAmount(),
                invoice.getTotalAmount(),
                invoice.getInvoiceStatus()
        );
    }
}