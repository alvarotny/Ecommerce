package com.ecommerce.platform.payment.domain.model;

import com.ecommerce.platform.shared.domain.exception.BusinessRuleViolationException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class Payment {

    private UUID id;
    private UUID orderId;
    private BigDecimal amount;
    private PaymentMethod method;
    private PaymentStatus status;
    private String transactionReference;
    private LocalDateTime processedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Payment() {
    }

    public static Payment create(UUID orderId, BigDecimal amount, PaymentMethod method) {
        Payment payment = new Payment();
        payment.orderId = orderId;
        payment.amount = amount;
        payment.method = method;
        payment.status = PaymentStatus.PENDING;
        return payment;
    }

    public static Payment reconstitute(UUID id, UUID orderId, BigDecimal amount,
                                       PaymentMethod method, PaymentStatus status,
                                       String transactionReference, LocalDateTime processedAt,
                                       LocalDateTime createdAt, LocalDateTime updatedAt) {
        Payment payment = new Payment();
        payment.id = id;
        payment.orderId = orderId;
        payment.amount = amount;
        payment.method = method;
        payment.status = status;
        payment.transactionReference = transactionReference;
        payment.processedAt = processedAt;
        payment.createdAt = createdAt;
        payment.updatedAt = updatedAt;
        return payment;
    }

    public void markAsCompleted(String transactionReference) {
        if (status != PaymentStatus.PENDING && status != PaymentStatus.PROCESSING) {
            throw new BusinessRuleViolationException("Payment can only be completed from PENDING or PROCESSING status");
        }
        this.status = PaymentStatus.COMPLETED;
        this.transactionReference = transactionReference;
        this.processedAt = LocalDateTime.now();
    }

    public void markAsFailed() {
        if (status != PaymentStatus.PENDING && status != PaymentStatus.PROCESSING) {
            throw new BusinessRuleViolationException("Payment can only fail from PENDING or PROCESSING status");
        }
        this.status = PaymentStatus.FAILED;
        this.processedAt = LocalDateTime.now();
    }

    public UUID getId() { return id; }
    public UUID getOrderId() { return orderId; }
    public BigDecimal getAmount() { return amount; }
    public PaymentMethod getMethod() { return method; }
    public PaymentStatus getStatus() { return status; }
    public String getTransactionReference() { return transactionReference; }
    public LocalDateTime getProcessedAt() { return processedAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
