package com.ecommerce.platform.payment.infrastructure.adapter.outbound.persistence.mapper;

import com.ecommerce.platform.payment.domain.model.Payment;
import com.ecommerce.platform.payment.domain.model.PaymentMethod;
import com.ecommerce.platform.payment.domain.model.PaymentStatus;
import com.ecommerce.platform.payment.infrastructure.adapter.outbound.persistence.entity.PaymentJpaEntity;

public final class PaymentPersistenceMapper {

    private PaymentPersistenceMapper() {
    }

    public static Payment toDomain(PaymentJpaEntity entity) {
        return Payment.reconstitute(
                entity.getId(),
                entity.getOrderId(),
                entity.getAmount(),
                PaymentMethod.valueOf(entity.getMethod()),
                PaymentStatus.valueOf(entity.getStatus()),
                entity.getTransactionReference(),
                entity.getProcessedAt(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public static PaymentJpaEntity toEntity(Payment payment) {
        PaymentJpaEntity entity = new PaymentJpaEntity();
        entity.setId(payment.getId());
        entity.setOrderId(payment.getOrderId());
        entity.setAmount(payment.getAmount());
        entity.setMethod(payment.getMethod().name());
        entity.setStatus(payment.getStatus().name());
        entity.setTransactionReference(payment.getTransactionReference());
        entity.setProcessedAt(payment.getProcessedAt());
        return entity;
    }
}
