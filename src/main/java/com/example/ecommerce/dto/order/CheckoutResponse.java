package com.example.ecommerce.dto.order;

import java.math.BigDecimal;

public class CheckoutResponse {

    private Integer orderId;
    private String orderStatus;

    private BigDecimal subtotal;
    private BigDecimal gstAmount;
    private BigDecimal qstAmount;
    private BigDecimal tax;
    private BigDecimal total;

    private String paymentStatus;
    private String transactionReference;

    public CheckoutResponse(
            Integer orderId,
            String orderStatus,
            BigDecimal subtotal,
            BigDecimal gstAmount,
            BigDecimal qstAmount,
            BigDecimal tax,
            BigDecimal total,
            String paymentStatus,
            String transactionReference) {

        this.orderId = orderId;
        this.orderStatus = orderStatus;
        this.subtotal = subtotal;
        this.gstAmount = gstAmount;
        this.qstAmount = qstAmount;
        this.tax = tax;
        this.total = total;
        this.paymentStatus = paymentStatus;
        this.transactionReference = transactionReference;
    }

    public Integer getOrderId() {
        return orderId;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getGstAmount() {
        return gstAmount;
    }

    public BigDecimal getQstAmount() {
        return qstAmount;
    }

    public BigDecimal getTax() {
        return tax;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public String getTransactionReference() {
        return transactionReference;
    }
}