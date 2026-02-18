package com.ecommerce.platform.payment.infrastructure.adapter.outbound.persistence;

import com.ecommerce.platform.payment.infrastructure.adapter.outbound.persistence.entity.PaymentJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataPaymentRepository extends JpaRepository<PaymentJpaEntity, UUID> {

    Optional<PaymentJpaEntity> findByOrderId(UUID orderId);

    boolean existsByOrderId(UUID orderId);
}
